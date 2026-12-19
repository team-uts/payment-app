package dev.teamuts.payment.app.api;

import dev.teamuts.payment.app.api.pg.PgWebhookPayload;
import dev.teamuts.payment.domain.pg.dto.infra.ExtPgWebhookEventDto;
import dev.teamuts.payment.domain.pg.usecase.ProcessPgWebhookEventUseCase;
import dev.teamuts.shared.http.response.ApiCommonResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(
    name = "Payment Gateway Webhook",
    description = "For webhook events from payment gateway providers")
@RestController
@RequestMapping("/v1/webhook")
@RequiredArgsConstructor
public class PgWebhookController {
  private final ProcessPgWebhookEventUseCase processPgWebhookEventUseCase;

  @Operation(
      summary = "Receive Webhook Event",
      description = "Processes webhook events received from various payment gateway providers.")
  @PostMapping("/{requestType}/{extPayProvider}")
  public ApiCommonResponse<String> processWebhookEvent(
      @PgWebhookPayload ExtPgWebhookEventDto event) {
    processPgWebhookEventUseCase.execute(event);

    return ApiCommonResponse.success("ok");
  }
}
