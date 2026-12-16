package dev.teamuts.payment.domain.payment.facade.pay.helper;

import dev.teamuts.payment.domain.payment.model.ExtPaymentTransaction;
import dev.teamuts.payment.domain.payment.model.PaymentTransaction;
import dev.teamuts.payment.domain.payment.service.PaymentService;
import dev.teamuts.payment.domain.payment.service.PaymentTransactionService;
import dev.teamuts.payment.domain.pg.error.ExtPaymentApiException;
import java.util.function.Predicate;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PayTransactionHelperProcessor {
  private final PaymentTransactionService paymentTransactionService;
  private final PaymentService paymentService;

  public <T extends ExtPaymentTransaction> void callExtPayApiWithConditionalSync(
      PaymentTransaction transaction, Supplier<T> apiCall, Predicate<T> doSyncCondition) {
    // call external API service
    T extTransaction = apiCall.get();

    if (doSyncCondition == null || doSyncCondition.test(extTransaction)) {
      // Update the external tx result in PaymentTransaction domain.
      paymentTransactionService.updateWithExtTransactionResult(transaction, extTransaction);

      // If external transaction is completed, record the pg completed time to Payment
      paymentService.recordPgCompletedTimeWithTransaction(transaction);
    }

    // If external tx call was failed, throw exception to stop the process.
    if (extTransaction.isFailed()) {
      throw ExtPaymentApiException.transactionFailed(extTransaction);
    }
  }

  public <T extends ExtPaymentTransaction> void callExtPayApiWithSync(
      PaymentTransaction transaction, Supplier<T> apiCall) {
    callExtPayApiWithConditionalSync(transaction, apiCall, null);
  }
}
