package dev.teamuts.payment.persistence.pg.entity;

import static dev.teamuts.shared.data.constant.DatabaseNaming.PREFIX_INDEX;

import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.payment.domain.pg.constant.PgRequestStatus;
import dev.teamuts.payment.domain.pg.constant.PgRequestType;
import dev.teamuts.payment.persistence.common.entity.BaseAuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.DynamicUpdate;

@DynamicUpdate
@Entity
@Table(
    catalog = "payment",
    name = "pg_external_requests",
    indexes = {
      @Index(name = PREFIX_INDEX + "_pger_memberid", columnList = "member_id"),
      @Index(name = PREFIX_INDEX + "_pger_pgrequestid", columnList = "pg_request_id"),
    })
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder(access = AccessLevel.PRIVATE)
public class PgExternalRequestJpaEntity extends BaseAuditableEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "pg_request_id", nullable = false, unique = true)
  private String pgRequestId;

  @Column(name = "member_id", nullable = false)
  private Long memberId;

  @Column(
      name = "source_request_id",
      comment = "the ID of the original request that triggered this external request")
  private Long sourceRequestId;

  @Column(name = "pg_provider", nullable = false)
  @Enumerated(EnumType.STRING)
  private ExternalPayProviderType pgProvider;

  @Column(name = "request_type", nullable = false)
  @Enumerated(EnumType.STRING)
  private PgRequestType requestType;

  @Column(name = "ext_operation", nullable = false)
  private String extOperation;

  @Column(name = "ext_detailed_message")
  private String extDetailedMessage;

  @Column(name = "ext_provider_secret")
  private String extProviderSecret;

  @Column(name = "status", nullable = false)
  @Enumerated(EnumType.STRING)
  private PgRequestStatus status;

  public static PgExternalRequestJpaEntity newEntity(
      String pgRequestId,
      Long memberId,
      Long sourceRequestId,
      ExternalPayProviderType pgProvider,
      PgRequestType requestType,
      String extOperation,
      String extDetailedMessage,
      String providerSecret,
      PgRequestStatus status) {
    return PgExternalRequestJpaEntity.builder()
        .pgRequestId(pgRequestId)
        .memberId(memberId)
        .sourceRequestId(sourceRequestId)
        .pgProvider(pgProvider)
        .requestType(requestType)
        .extOperation(extOperation)
        .extDetailedMessage(extDetailedMessage)
        .extProviderSecret(providerSecret)
        .status(status)
        .build();
  }

  public void updateStatus(PgRequestStatus newStatus) {
    this.status = newStatus;
  }

  public void updateSourceRequestId(Long sourceRequestId) {
    this.sourceRequestId = sourceRequestId;
  }
}
