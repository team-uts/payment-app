package dev.teamuts.payment.persistence.payment.entity;

import static dev.teamuts.shared.data.constant.DatabaseNaming.PREFIX_INDEX;

import dev.teamuts.payment.domain.payment.constant.PaymentMethodStatus;
import dev.teamuts.payment.domain.payment.constant.PaymentMethodType;
import dev.teamuts.payment.domain.payment.model.PaymentMethod;
import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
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

@Entity
@Table(
    catalog = "payment",
    name = "payment_methods",
    indexes = {
      @Index(name = PREFIX_INDEX + "_pm_memberid", columnList = "member_id"),
    })
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder(access = AccessLevel.PRIVATE)
public class PaymentMethodJpaEntity extends BaseAuditableEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "member_id", nullable = false)
  private Long memberId;

  @Column(name = "ext_pay_provider", nullable = false)
  @Enumerated(EnumType.STRING)
  private ExternalPayProviderType extPayProvider;

  @Column(name = "method_type", nullable = false)
  @Enumerated(EnumType.STRING)
  private PaymentMethodType methodType;

  // TODO: Consider encrypting the provider token for security purposes
  @Column(name = "provider_token", nullable = false)
  private String providerToken;

  @Column(name = "default_method", nullable = false)
  private Boolean defaultMethod;

  @Column(name = "status", nullable = false)
  @Enumerated(EnumType.STRING)
  private PaymentMethodStatus status;

  public static PaymentMethodJpaEntity fromDomain(PaymentMethod paymentMethod) {
    return PaymentMethodJpaEntity.builder()
        .id(paymentMethod.getId())
        .memberId(paymentMethod.getMemberId())
        .extPayProvider(paymentMethod.getExtPayProviderType())
        .providerToken(paymentMethod.getProviderToken())
        .methodType(paymentMethod.getMethodType())
        .defaultMethod(paymentMethod.getDefaultMethod())
        .status(paymentMethod.getStatus())
        .build();
  }
}
