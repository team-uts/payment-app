package dev.teamuts.payment.domain.payment.model.sub;

import dev.teamuts.payment.domain.payment.constant.PaySequenceType;
import dev.teamuts.payment.domain.payment.constant.PaymentStatus;
import dev.teamuts.payment.domain.payment.constant.PaymentTransactionStatus;
import dev.teamuts.payment.domain.payment.model.PaymentTransaction;
import java.util.List;
import java.util.stream.IntStream;

/**
 * Defines the rules that map the statuses {@link PaymentTransactionStatus} of a {@link
 * PaymentTransaction} to the status of the Payment itself.
 *
 * <p>Transactions are processed in sequence order {@link PaySequenceType} and <b>a transaction can
 * start only after the previous one {@link PaymentTransactionStatus#COMPLETED}</b>, so the sequence
 * always looks like {@code (COMPLETED, INIT|FAILED|PENDING|...)}. The Payment status is therefore
 * decided by a single <b>current step</b> that's the first non-COMPLETED transaction, plus whether
 * any earlier step was already done.
 *
 * <table>
 *   <caption>Payment status by transaction sequence</caption>
 *   <thead>
 *     <tr>
 *       <th scope="col">Case</th>
 *       <th scope="col">First transaction</th>
 *       <th scope="col">Second transaction</th>
 *       <th scope="col">Payment status</th>
 *       <th scope="col">Reason</th>
 *     </tr>
 *   </thead>
 *   <tbody>
 *     <tr>
 *       <th scope="row">1</th>
 *       <td>{@code FAILED}</td>
 *       <td>{@code INIT}</td>
 *       <td>{@code FAILED}</td>
 *       <td>No funds were taken. The payment failed.</td>
 *     </tr>
 *     <tr>
 *       <th scope="row">2</th>
 *       <td>{@code PENDING}</td>
 *       <td>{@code INIT}</td>
 *       <td>{@code PENDING}</td>
 *       <td>The gateway result is unknown (e.g. a timeout).</td>
 *     </tr>
 *     <tr>
 *       <th scope="row">3</th>
 *       <td>{@code ACTION_REQUIRED}</td>
 *       <td>{@code INIT}</td>
 *       <td>{@code PENDING}</td>
 *       <td>Waiting for payer action (e.g. 3DS).</td>
 *     </tr>
 *     <tr>
 *       <th scope="row">4</th>
 *       <td>{@code COMPLETED}</td>
 *       <td>{@code FAILED}</td>
 *       <td>{@code PENDING}</td>
 *       <td>Partial payment. Retry required.</td>
 *     </tr>
 *     <tr>
 *       <th scope="row">5</th>
 *       <td>{@code COMPLETED}</td>
 *       <td>{@code PENDING}</td>
 *       <td>{@code PENDING}</td>
 *       <td>Partial payment. Retry required.</td>
 *     </tr>
 *     <tr>
 *       <th scope="row">6</th>
 *       <td>{@code COMPLETED}</td>
 *       <td>{@code ACTION_REQUIRED}</td>
 *       <td>{@code PENDING}</td>
 *       <td>Partial payment. Retry required.</td>
 *     </tr>
 *     <tr>
 *       <th scope="row">7</th>
 *       <td>{@code COMPLETED}</td>
 *       <td>{@code COMPLETED}</td>
 *       <td>{@code COMPLETED}</td>
 *       <td>Both transactions completed.</td>
 *     </tr>
 *     <tr>
 *       <th scope="row">8</th>
 *       <td>{@code COMPLETED}</td>
 *       <td>{@code CANCELED}</td>
 *       <td>Not allowed</td>
 *       <td>Invalid transaction sequence.</td>
 *     </tr>
 *     <tr>
 *       <th scope="row">9</th>
 *       <td>{@code READY} or {@code INIT}</td>
 *       <td>{@code INIT}</td>
 *       <td>{@code READY}</td>
 *       <td>The first step is incomplete.</td>
 *     </tr>
 *   </tbody>
 * </table>
 *
 * <p>The ({@code COMPLETED}, {@code NON_COMPLETED}) cases should be figured out and processed again
 * if needed, because these cases mean that the first step was already done, and they have
 * discrepancies with other steps. (e.g., PG payment done, but point payment failed.)
 *
 * <p>Anything else - no transaction at all, or a current step still INIT / READY - means the
 * payment is simply still running, so it stays {@link PaymentStatus#READY}.
 *
 * <p>Constraints: After the tx which is not COMPLETED, all the following txs must be INIT status.
 */
public class PaymentStatusRuleResolver {
  private static final int FIRST_STEP_INDEX = 0;
  private static final int ALL_COMPLETED_STEP = -1;

  /**
   * @param transactions the payment's transactions, sorted by sequence order
   * @return the status the owning Payment should hold
   */
  public static PaymentStatus resolve(List<PaymentTransaction> transactions) {
    // not allowed for empty transaction list
    if (transactions.isEmpty()) {
      throw new IllegalArgumentException("Ordered transactions must not be empty");
    }

    // find the index of the last non-completed transaction
    int currentNonCompletedIndex = indexOfCurrentNonCompletedStep(transactions);

    // all the transactions completed (Case 7)
    if (currentNonCompletedIndex == ALL_COMPLETED_STEP) {
      return PaymentStatus.COMPLETED;
    }

    // check all the subsequent tx statuses after the last non-completed tx.
    checkIfSubsequentTransactionsAreAllInit(transactions, currentNonCompletedIndex);

    // an earlier step already succeeded, so the payment needs settlement, retry or either way.
    if (currentNonCompletedIndex > FIRST_STEP_INDEX) {
      return PaymentStatus.PENDING;
    }

    // the first step has not been done yet - the first step alone decides.
    return switch (transactions.get(currentNonCompletedIndex).getStatus()) {
      case INIT, READY -> PaymentStatus.READY;
      case PENDING, ACTION_REQUIRED -> PaymentStatus.PENDING;
      case FAILED -> PaymentStatus.FAILED;
      case CANCELED -> PaymentStatus.CANCELED;
      case COMPLETED, DISCARDED ->
          throw new IllegalStateException("The current step must not be COMPLETED or DISCARDED");
    };
  }

  /**
   * @return the index of the first transaction that is not COMPLETED, or {@link
   *     #ALL_COMPLETED_STEP} when every transaction is COMPLETED
   */
  private static int indexOfCurrentNonCompletedStep(List<PaymentTransaction> transactions) {
    return IntStream.range(FIRST_STEP_INDEX, transactions.size())
        .filter(index -> transactions.get(index).isNotCompleted())
        .findFirst()
        .orElse(ALL_COMPLETED_STEP);
  }

  private static void checkIfSubsequentTransactionsAreAllInit(
      List<PaymentTransaction> transactions, int index) {
    boolean allInit =
        transactions.subList(index + 1, transactions.size()).stream()
            .allMatch(PaymentTransaction::isInit);

    if (allInit) {
      return;
    }

    throw new IllegalStateException(
        "After the tx which is not COMPLETED, all the following txs must be INIT status (payment ID: %d)"
            .formatted(transactions.getFirst().getPaymentId()));
  }
}
