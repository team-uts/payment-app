package dev.teamuts.payment.infra.point.adapter;

import dev.teamuts.payment.domain.payment.model.PaymentTransaction;
import dev.teamuts.payment.domain.point.constant.OwnerType;
import dev.teamuts.payment.domain.point.model.ExtPointPaymentTransaction;
import dev.teamuts.payment.domain.point.port.infra.PointApiPort;
import dev.teamuts.payment.infra.point.client.PointBalanceHttpClient;
import dev.teamuts.payment.infra.point.client.PointHttpClient;
import dev.teamuts.payment.infra.point.constant.PointOperationType;
import dev.teamuts.payment.infra.point.mapper.PointPayTransactionConverter;
import dev.teamuts.payment.infra.point.request.PointRedeemRequest;
import dev.teamuts.payment.infra.point.utils.ExtApiOperationExecutor;
import dev.teamuts.shared.domain.annotation.InfraAdapter;
import dev.teamuts.shared.domain.model.Point;
import java.time.ZonedDateTime;
import lombok.RequiredArgsConstructor;

@InfraAdapter
@RequiredArgsConstructor
public class UserPointApiAdapter implements PointApiPort {
  private final PointBalanceHttpClient pointBalanceHttpClient;
  private final PointHttpClient pointHttpClient;
  private final ExtApiOperationExecutor extApiOperationExecutor;
  private final PointPayTransactionConverter pointPayTransactionConverter;

  @Override
  public boolean validatePointUsage(Long memberId, Point pointAmount) {
    return extApiOperationExecutor
        .operation(PointOperationType.VALIDATE_POINT_USAGE)
        .call(() ->
            pointBalanceHttpClient.getPointUsageValidation(
                memberId, OwnerType.USER, pointAmount.getCurrency(), pointAmount.getValue()))
        .then((operationType, response) -> response.canUse())
        .execute();
  }

  @Override
  public ExtPointPaymentTransaction redeemPointsForPayment(
      PaymentTransaction transaction, ZonedDateTime pgTransactedAt) {
    return extApiOperationExecutor
        .operation(PointOperationType.REDEEM_USER_POINTS)
        .call(() ->
            pointHttpClient.redeemPoints(
                PointRedeemRequest.userBalance(transaction, pgTransactedAt)))
        .then((operationType, response) ->
            pointPayTransactionConverter.convertResponseToModel(
                transaction, response.pointTransaction(), operationType))
        .onFailure((operationType, error) ->
            pointPayTransactionConverter.convertBusinessErrorToModel(
                transaction, operationType, error))
        .onClientException((operationType, exception) ->
            pointPayTransactionConverter.convertToModelWithRestClientException(
                transaction, operationType, exception))
        .onException((operationType, exception) ->
            pointPayTransactionConverter.convertToModelWithException(
                transaction, operationType, exception))
        .execute();
  }

  @Override
  public ExtPointPaymentTransaction retrievePointTransaction(PaymentTransaction payTransaction) {
    return extApiOperationExecutor
        .operation(PointOperationType.RETRIEVE_POINT_TRANSACTION)
        .call(() -> {
          if (payTransaction.getExtPayTransactionId() != null) {
            return pointBalanceHttpClient.getPointTransactionByTxId(
                payTransaction.getMemberId(),
                OwnerType.USER,
                payTransaction.getAmount().getCurrency(),
                payTransaction.getExtPayTransactionId());
          }

          return pointBalanceHttpClient.getPointTransaction(
              payTransaction.getMemberId(),
              OwnerType.USER,
              payTransaction.getAmount().getCurrency(),
              payTransaction.getPaymentType(),
              payTransaction.getPaymentId().toString());
        })
        .then((operationType, response) ->
            pointPayTransactionConverter.convertResponseToModel(
                payTransaction, response.pointTransaction(), operationType))
        .execute();
  }
}
