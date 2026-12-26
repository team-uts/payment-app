package dev.teamuts.payment.domain.pg.model;

import dev.teamuts.payment.domain.pg.constant.*;
import dev.teamuts.payment.domain.pg.dto.infra.ExtPgPaymentMethodOperationDto;
import dev.teamuts.payment.domain.pg.dto.infra.ExtPgWebhookEventDto;
import dev.teamuts.shared.domain.annotation.DomainModel;
import dev.teamuts.shared.domain.constant.ModelSourceType;
import dev.teamuts.shared.domain.model.BaseIdentifiableModel;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import org.springframework.util.Assert;

@DomainModel
@Getter
public class PgExternalRequest extends BaseIdentifiableModel<Long> {
  private String pgRequestId;
  private Long memberId;
  // the ID of the original request that triggered this external request
  private Long sourceRequestId;
  private ExternalPayProviderType pgProvider;
  private PgRequestType requestType;
  private String extOperation;
  private String extDetailedMessage;
  private String providerSecret;
  private PgRequestStatus status;

  @Builder(access = AccessLevel.PRIVATE, toBuilder = true)
  private PgExternalRequest(
      @Builder.ObtainVia(method = "getId") Long id,
      @Builder.ObtainVia(method = "getSourceType") ModelSourceType sourceType,
      String pgRequestId,
      Long memberId,
      Long sourceRequestId,
      ExternalPayProviderType pgProvider,
      PgRequestType requestType,
      String extOperation,
      String extDetailedMessage,
      String providerSecret,
      PgRequestStatus status) {
    super(id, sourceType);
    this.pgRequestId = pgRequestId;
    this.memberId = memberId;
    this.sourceRequestId = sourceRequestId;
    this.pgProvider = pgProvider;
    this.requestType = requestType;
    this.extOperation = extOperation;
    this.extDetailedMessage = extDetailedMessage;
    this.providerSecret = providerSecret;
    this.status = status;
  }

  public static PgExternalRequest initPaymentMethodSetup(
      ExtPgPaymentMethodOperationDto paymentMethodOperation) {
    return PgExternalRequest.builder()
        .sourceType(ModelSourceType.LOGIC)
        .pgRequestId(paymentMethodOperation.getPgOperationId())
        .memberId(paymentMethodOperation.getMemberId())
        .pgProvider(paymentMethodOperation.getPgProvider())
        .requestType(PgRequestType.PAYMENT_METHOD_SETUP)
        .extOperation(paymentMethodOperation.getPgOperationName())
        .providerSecret(paymentMethodOperation.getPgProviderSecret())
        .status(PgRequestStatus.INIT)
        .build();
  }

  public static PgExternalRequest initWebhookEvent(ExtPgWebhookEventDto webhookEvent) {
    return PgExternalRequest.builder()
        .sourceType(ModelSourceType.LOGIC)
        .pgRequestId(webhookEvent.getOriginObjectId())
        .memberId(webhookEvent.getMemberId())
        .pgProvider(webhookEvent.getExtPayProvider())
        .requestType(webhookEvent.getRequestType())
        .extOperation(webhookEvent.getPgOperationName())
        .extDetailedMessage(webhookEvent.getPgDetailedMessage())
        .status(PgRequestStatus.INIT)
        .build();
  }

  public static PgExternalRequest fromDatabase(
      Long id,
      String pgRequestId,
      Long memberId,
      Long sourceRequestId,
      ExternalPayProviderType pgProvider,
      PgRequestType requestType,
      String extOperation,
      String extDetailedMessage,
      String providerSecret,
      PgRequestStatus status) {
    return PgExternalRequest.builder()
        .id(id)
        .sourceType(ModelSourceType.DATABASE)
        .pgRequestId(pgRequestId)
        .memberId(memberId)
        .sourceRequestId(sourceRequestId)
        .pgProvider(pgProvider)
        .requestType(requestType)
        .extOperation(extOperation)
        .extDetailedMessage(extDetailedMessage)
        .providerSecret(providerSecret)
        .status(status)
        .build();
  }

  public boolean isSameRequestTypeWith(PgExternalRequest other) {
    return this.requestType == other.requestType;
  }

  public boolean isCompleted() {
    return this.status == PgRequestStatus.COMPLETED;
  }

  public void completed() {
    this.checkPersisted();

    this.status = PgRequestStatus.COMPLETED;
  }

  public void updateStatusBasedOnWebhookProcessingResult(
      PgWebhookEventProcessResultType processResultType) {
    this.status = processResultType.getPgRequestStatus();
  }

  public void associateWithSource(PgExternalRequest source) {
    source.checkPersisted();
    this.checkPersisted();

    Assert.state(
        this.isSameRequestTypeWith(source),
        () ->
            "Request types must match for association. (target: %s, source: %s)"
                .formatted(this.requestType, source.requestType));

    this.sourceRequestId = source.getId();
  }
}
