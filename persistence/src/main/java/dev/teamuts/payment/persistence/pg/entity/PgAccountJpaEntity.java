package dev.teamuts.payment.persistence.pg.entity;

import static dev.teamuts.shared.data.constant.DatabaseNaming.PREFIX_UNIQUE;

import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.payment.domain.pg.constant.PgAccountStatus;
import dev.teamuts.payment.persistence.common.entity.BaseAuditableEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(
    catalog = "payment",
    name = "pg_accounts",
    uniqueConstraints = {
      @UniqueConstraint(
          name = PREFIX_UNIQUE + "_pga_memberid_pgprovider",
          columnNames = {"member_id", "pg_provider"}),
    })
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder(access = AccessLevel.PRIVATE)
public class PgAccountJpaEntity extends BaseAuditableEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "member_id", nullable = false, unique = true)
  private Long memberId;

  @Column(name = "pg_account_id", nullable = false, unique = true)
  private String pgAccountId;

  @Column(name = "pg_provider", nullable = false)
  @Enumerated(EnumType.STRING)
  private ExternalPayProviderType pgProvider;

  @Column(name = "status", nullable = false)
  @Enumerated(EnumType.STRING)
  private PgAccountStatus status;

  public static PgAccountJpaEntity newEntity(
      Long memberId,
      String pgAccountId,
      ExternalPayProviderType pgProvider,
      PgAccountStatus status) {
    return PgAccountJpaEntity.builder()
        .memberId(memberId)
        .pgAccountId(pgAccountId)
        .pgProvider(pgProvider)
        .status(status)
        .build();
  }
}
