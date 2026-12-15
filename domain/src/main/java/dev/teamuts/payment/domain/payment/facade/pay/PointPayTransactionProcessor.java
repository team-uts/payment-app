package dev.teamuts.payment.domain.payment.facade.pay;

import dev.teamuts.payment.domain.common.process.DomainProcessStepPipeline;
import dev.teamuts.payment.domain.payment.constant.PaySequenceType;
import dev.teamuts.payment.domain.payment.model.Payment;
import dev.teamuts.payment.domain.payment.model.PaymentTransaction;
import dev.teamuts.payment.domain.payment.service.PaymentService;
import dev.teamuts.payment.domain.payment.service.PaymentTransactionService;
import dev.teamuts.payment.domain.point.service.PointService;
import dev.teamuts.shared.data.annotation.AppTransactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;

@Component
@RequiredArgsConstructor
public class PointPayTransactionProcessor implements PayTransactionProcessor {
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
        .stopWhen(PaymentTransaction::cannotContinueProcessingPay)
        .runIf(PaymentTransaction::isInit, paymentTransactionService::readyForPay)
        .runIf(
            PaymentTransaction::isReady,
            tx -> {
              Payment payment = paymentService.getPayment(tx.getPaymentId());

              pointService.redeemPointsForPayment(tx, payment.getPgCompletedAt());
            });
  }
}
