package dev.teamuts.payment.domain.payment.model;

import dev.teamuts.payment.domain.payment.constant.PaySequenceType;
import dev.teamuts.payment.domain.payment.constant.PaymentStatus;
import dev.teamuts.payment.domain.payment.error.PaymentException;
import dev.teamuts.payment.domain.payment.error.PaymentTransactionErrorCode;
import dev.teamuts.payment.domain.payment.model.sub.PaymentStatusRuleResolver;
import dev.teamuts.shared.domain.model.BaseIdentifiableModelCollection;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class PaymentTransactions extends BaseIdentifiableModelCollection<Long, PaymentTransaction> {
  private PaymentTransactions(List<PaymentTransaction> transactions) {
    super(
        transactions.stream()
            .sorted((Comparator.comparingInt(tx -> tx.getSequenceType().getSeqNumber())))
            .toList());
  }

  public static PaymentTransactions ofOrEmpty(List<PaymentTransaction> paymentTransactions) {
    return new PaymentTransactions(paymentTransactions);
  }

  public static PaymentTransactions of(List<PaymentTransaction> paymentTransactions) {
    if (paymentTransactions.isEmpty()) {
      throw new IllegalArgumentException("paymentTransactions must not be empty");
    }

    return ofOrEmpty(paymentTransactions);
  }

  public static PaymentTransactions empty() {
    return new PaymentTransactions(Collections.emptyList());
  }

  /**
   * create new init transactions from valid payment.
   *
   * @param payment target payment to process (only for {@link PaymentStatus#READY} status)
   * @return new INIT transactions for every applicable sequence type
   */
  public static PaymentTransactions initFromPayment(Payment payment) {
    if (payment.isNotInit()) {
      throw PaymentException.of(PaymentTransactionErrorCode.CANNOT_GENERATE_TXS, payment.getId());
    }

    // initialize new tx based on the pay sequence type condition.
    // first, filter with the condition where the sequence type is applicable to this payment.
    List<PaymentTransaction> transactions =
        Arrays.stream(PaySequenceType.values())
            .filter(seqType -> seqType.isApplicableTo(payment))
            .sorted(Comparator.comparingInt(PaySequenceType::getSeqNumber))
            .map(seqType -> seqType.initTransaction(payment))
            .toList();

    return of(transactions);
  }

  /**
   * Initialize missing transactions for the given payment.
   *
   * @param payment the payment for which to initialize missing transactions
   * @return a new PaymentTransactions instance with the missing transactions
   */
  public PaymentTransactions initMissingTransactions(Payment payment) {
    if (payment.isNotUpdatable()) {
      return PaymentTransactions.empty();
    }

    Set<PaySequenceType> existingTypes =
        elements().stream()
            .filter(PaymentTransaction::isNotDiscarded)
            .map(PaymentTransaction::getSequenceType)
            .collect(Collectors.toSet());

    List<PaymentTransaction> missingTransactions =
        Arrays.stream(PaySequenceType.values())
            .filter(seqType -> seqType.isApplicableTo(payment))
            .filter(seqType -> !existingTypes.contains(seqType))
            .sorted(Comparator.comparingInt(PaySequenceType::getSeqNumber))
            .map(seqType -> seqType.initTransaction(payment))
            .toList();

    return ofOrEmpty(missingTransactions);
  }

  public void processInSequence(Consumer<PaymentTransaction> processor) {
    for (PaymentTransaction transaction : elements()) {
      processor.accept(transaction);

      // if the tx is not completed, stop processing the next txs.
      if (transaction.isNotCompleted()) {
        break;
      }
    }
  }

  public PaymentStatus resolvePaymentStatus() {
    return PaymentStatusRuleResolver.resolve(elements());
  }

  public Long getCommonPaymentId() {
    if (elements().isEmpty()) {
      throw new IllegalStateException("PaymentTransactions is empty");
    }

    List<Long> paymentIds =
        elements().stream().map(PaymentTransaction::getPaymentId).distinct().toList();

    if (paymentIds.size() > 1) {
      throw new IllegalStateException(
          "PaymentTransactions contains different paymentIds: " + paymentIds);
    }

    return paymentIds.getFirst();
  }

  /**
   * It currently returns one {@code pgCompletedAt} from the completed transactions.<br>
   * In the future, they may require multiple {@code pgCompletedAt} values<br>
   * in a single {@link Payment}.
   */
  public ZonedDateTime getPgCompletedAtOrNull() {
    if (elements().isEmpty()) {
      return null;
    }

    // currently assume there is at most one getPgCompletedAt value.
    return elements().stream()
        .map(PaymentTransaction::getExtPayCompletedAt)
        .filter(Objects::nonNull)
        .findFirst()
        .orElse(null);
  }

  public PaymentTransactions merge(PaymentTransactions other) {
    List<PaymentTransaction> mergedTransactions = new ArrayList<>(this.elements());

    mergedTransactions.addAll(other.elements());

    return new PaymentTransactions(mergedTransactions);
  }
}
