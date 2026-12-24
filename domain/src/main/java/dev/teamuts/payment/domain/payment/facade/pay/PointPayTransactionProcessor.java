package dev.teamuts.payment.domain.payment.facade.pay;

import dev.teamuts.payment.domain.common.process.DomainProcessStepPipeline;
import dev.teamuts.payment.domain.payment.constant.PaySequenceType;
import dev.teamuts.payment.domain.payment.facade.pay.helper.PayTransactionHelperProcessor;
import dev.teamuts.payment.domain.payment.model.Payment;
import dev.teamuts.payment.domain.payment.model.PaymentTransaction;
import dev.teamuts.payment.domain.payment.service.PaymentService;
import dev.teamuts.payment.domain.payment.service.PaymentTransactionService;
import dev.teamuts.payment.domain.point.model.ExtPointPaymentTransaction;
import dev.teamuts.payment.domain.point.service.PointService;
import dev.teamuts.shared.data.annotation.AppTransactional;
import dev.teamuts.shared.utils.AppTimeUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;

@Component
@RequiredArgsConstructor
public class PointPayTransactionProcessor implements PayTransactionProcessor {
  private final PayTransactionHelperProcessor payTransactionHelperProcessor;
  private final PaymentTransactionService paymentTransactionService;
  private final PaymentService paymentService;
  private final PointService pointService;

  @Override
  public boolean supports(PaySequenceType key) {
    return key == PaySequenceType.POINT;
  }

  @Override
  @AppTransactional(propagation = Propagation.NOT_SUPPORTED)
  public void pay(PaymentTransaction transaction) {
    DomainProcessStepPipeline.start(transaction)
        .run(tx ->
            // if the point tx not exists (invalid_request), not sync with pay tx.
            payTransactionHelperProcessor.callExtPayApiWithConditionalSync(
                tx,
                () -> pointService.retrievePointTransaction(tx),
                ExtPointPaymentTransaction::isNotInvalidRequest))
        .stopWhen(PaymentTransaction::cannotContinueProcessingPay)
        .runIf(PaymentTransaction::isInit, paymentTransactionService::readyForPay)
        .runIf(
            PaymentTransaction::isReady,
            tx -> {
              // get payment to retrieve pgCompletedAt for point redemption
              Payment payment = paymentService.getPayment(tx.getPaymentId());

              payTransactionHelperProcessor.callExtPayApiWithSync(
                  tx,
                  () ->
                      // resolvePgCompletedAt(defaultTime) >> user can pay only with points.
                      pointService.redeemPointsForPayment(
                          tx, payment.resolvePayCompletedAt(AppTimeUtils.getNowTime())));
            });
  }
}
