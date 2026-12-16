package dev.teamuts.payment.infra.point.client;

import dev.teamuts.payment.domain.payment.constant.PaymentType;
import dev.teamuts.payment.domain.point.constant.OwnerType;
import dev.teamuts.payment.infra.point.response.GetPointTransactionResponse;
import dev.teamuts.payment.infra.point.response.PointUsageValidationResponse;
import dev.teamuts.shared.domain.constant.Currency;
import dev.teamuts.shared.http.response.ApiCommonResponse;
import java.math.BigDecimal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange("/v1/point-balances")
public interface PointBalanceHttpClient {
  @GetExchange("/{memberId}/{ownerType}/{currency}/usage/validation")
  ApiCommonResponse<PointUsageValidationResponse> getPointUsageValidation(
      @PathVariable("memberId") Long memberId,
      @PathVariable("ownerType") OwnerType ownerType,
      @PathVariable("currency") Currency currency,
      @RequestParam("pointAmount") BigDecimal pointAmount);

  @GetExchange("/{memberId}/{ownerType}/{currency}/transactions")
  ApiCommonResponse<GetPointTransactionResponse> getPointTransaction(
      @PathVariable("memberId") Long memberId,
      @PathVariable("ownerType") OwnerType ownerType,
      @PathVariable("currency") Currency currency,
      @RequestParam("paymentType") PaymentType paymentType,
      @RequestParam("payTransactionId") String payTransactionId);

  @GetExchange("/{memberId}/{ownerType}/{currency}/transactions/{transactionId}")
  ApiCommonResponse<GetPointTransactionResponse> getPointTransactionByTxId(
      @PathVariable("memberId") Long memberId,
      @PathVariable("ownerType") OwnerType ownerType,
      @PathVariable("currency") Currency currency,
      @PathVariable("transactionId") String transactionId);
}
