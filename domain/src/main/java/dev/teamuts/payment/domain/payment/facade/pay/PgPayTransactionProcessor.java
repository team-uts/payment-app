package dev.teamuts.payment.domain.payment.facade.pay;

import dev.teamuts.payment.domain.common.process.DomainProcessStepPipeline;
import dev.teamuts.payment.domain.payment.constant.PaySequenceType;
import dev.teamuts.payment.domain.payment.facade.pay.helper.PayTransactionHelperProcessor;
import dev.teamuts.payment.domain.payment.model.PaymentMethod;
import dev.teamuts.payment.domain.payment.model.PaymentTransaction;
import dev.teamuts.payment.domain.payment.service.PaymentMethodService;
import dev.teamuts.payment.domain.pg.model.ExtPgPaymentTransaction;
import dev.teamuts.payment.domain.pg.model.PgAccount;
import dev.teamuts.payment.domain.pg.port.infra.ExternalPgPaymentServicePort;
import dev.teamuts.payment.domain.pg.service.ExtPgPaymentServiceProvider;
import dev.teamuts.payment.domain.pg.service.PgAccountService;
import dev.teamuts.shared.data.annotation.AppTransactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;

@Component
@RequiredArgsConstructor
public class PgPayTransactionProcessor implements PayTransactionProcessor {
  private final PayTransactionHelperProcessor payTransactionHelperProcessor;
  private final PgAccountService pgAccountService;
  private final PaymentMethodService paymentMethodService;
  private final ExtPgPaymentServiceProvider pgPaymentServiceProvider;

  @Override
  public boolean supports(PaySequenceType key) {
    return key == PaySequenceType.PG_PAY;
  }

  /**
   * Ultimately, this process aims to confirm the payment.<br>
   * 1. check the previously created PG tx.<br>
   * 2. create new PG tx.<br>
   * 3. confirm the PG tx. >> require to handle ReadTimeout error (PENDING)
   *
   * @param transaction the payment transaction to process
   */
  @Override
  @AppTransactional(propagation = Propagation.NOT_SUPPORTED)
  public void pay(PaymentTransaction transaction) {
    ExternalPgPaymentServicePort pgService =
        pgPaymentServiceProvider.getInstance(transaction.getExtPayProvider());

    // 1. retrieve tx from PG to check if the transaction is already created.
    // if the tx is already associated with PG, then execute synchronization with PG again.
    DomainProcessStepPipeline.start(transaction)
        .runIf(
            PaymentTransaction::isAlreadyAssociatedWithPg,
            tx -> {
              // when the PG tx is not found (invalid_request), the PG tx will not be updated to DB
              payTransactionHelperProcessor.callExtPayApiWithConditionalSync(
                  tx,
                  () -> pgService.retrievePgPaymentTransaction(tx),
                  ExtPgPaymentTransaction::isNotInvalidRequest);
            })
        // 2. Check if the transaction can continue processing PG pay.
        // (INIT, CREATED only permitted here to continue)
        .stopWhen(PaymentTransaction::cannotContinueProcessingPay)
        // 3. In case app tx is not associated with PG tx
        .runIf(
            PaymentTransaction::needsPgAssociation,
            tx -> {
              // 3-1. Retrieve PGAccount to create new PG tx
              PgAccount pgAccount =
                  pgAccountService.getPgAccountByMemberId(tx.getMemberId(), tx.getExtPayProvider());

              // 3-2. Retrieve PaymentMethod to create new PG tx
              PaymentMethod paymentMethod =
                  paymentMethodService.getActivePaymentMethodById(tx.getPayMethodId());

              // 3-3. Create new PG tx
              payTransactionHelperProcessor.callExtPayApiWithSync(
                  tx, () -> pgService.createPgTransaction(transaction, pgAccount, paymentMethod));
            })
        // 4. Only in case the PG tx can be confirmed, confirm it.
        .runIf(
            PaymentTransaction::canBeConfirmed,
            tx -> {
              payTransactionHelperProcessor.callExtPayApiWithSync(
                  tx, () -> pgService.confirmPgTransaction(tx));
            });
  }
}
