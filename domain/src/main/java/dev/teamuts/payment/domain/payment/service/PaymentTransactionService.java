package dev.teamuts.payment.domain.payment.service;

import dev.teamuts.payment.domain.payment.model.ExtPaymentTransaction;
import dev.teamuts.payment.domain.payment.model.Payment;
import dev.teamuts.payment.domain.payment.model.PaymentTransaction;
import dev.teamuts.payment.domain.payment.model.PaymentTransactions;
import dev.teamuts.payment.domain.payment.port.persistence.PaymentTransactionReaderPort;
import dev.teamuts.payment.domain.payment.port.persistence.PaymentTransactionStorePort;
import dev.teamuts.payment.domain.payment.port.persistence.PaymentTransactionUpdatePort;
import dev.teamuts.shared.data.annotation.AppTransactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentTransactionService {
  private final PaymentTransactionStorePort paymentTransactionStorePort;
  private final PaymentTransactionReaderPort paymentTransactionReaderPort;
  private final PaymentTransactionUpdatePort paymentTransactionUpdatePort;

  @AppTransactional
  public PaymentTransactions getTransactionsOrCreateInit(Payment payment) {
    PaymentTransactions transactions =
        paymentTransactionReaderPort.retrieveAllByPaymentId(payment.getId());

    // If transactions already exist, return them without creating new INIT txs
    if (transactions.isNotEmpty()) {
      return transactions;
    }

    // Create an INIT tx from payment
    PaymentTransactions newTransactions = PaymentTransactions.initFromPayment(payment);

    // Store all new txs
    return paymentTransactionStorePort.storeAll(newTransactions);
  }

  @AppTransactional
  public PaymentTransactions getTransactions(Payment payment) {
    return paymentTransactionReaderPort.retrieveAllByPaymentId(payment.getId());
  }

  @AppTransactional
  public void updateWithExtTransactionResult(
      PaymentTransaction transaction, ExtPaymentTransaction pgResult) {
    transaction.updateExtTransactionInfo(pgResult);

    paymentTransactionUpdatePort.updatePGTransactionInfo(transaction);
  }

  @AppTransactional
  public void updateWithAppException(PaymentTransaction transaction, Exception exception) {
    transaction.updateWithAppException(exception);

    paymentTransactionUpdatePort.updateDetailMessage(transaction);
  }

  @AppTransactional
  public void readyForPay(PaymentTransaction transaction) {
    transaction.ready();

    paymentTransactionUpdatePort.updateStatus(transaction);
  }
}
