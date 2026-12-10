package dev.teamuts.payment.persistence.payment.repository;

import dev.teamuts.payment.domain.order.constant.AppServiceType;
import dev.teamuts.payment.domain.payment.constant.PaymentType;
import dev.teamuts.payment.persistence.payment.entity.PaymentJpaEntity;
import dev.teamuts.payment.persistence.payment.repository.custom.PaymentQueryRepository;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface PaymentRepository
    extends JpaRepository<PaymentJpaEntity, Long>, PaymentQueryRepository {
  Optional<PaymentJpaEntity> findByOrderIdAndServiceTypeAndPaymentType(
      Long orderId, AppServiceType serviceType, PaymentType paymentType);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  Optional<PaymentJpaEntity> findLockById(Long id);
}
