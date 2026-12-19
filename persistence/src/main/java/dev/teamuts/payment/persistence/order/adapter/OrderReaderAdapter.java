package dev.teamuts.payment.persistence.order.adapter;

import dev.teamuts.payment.domain.order.model.ExternalOrderKey;
import dev.teamuts.payment.domain.order.model.Order;
import dev.teamuts.payment.domain.order.port.persistence.OrderReaderPort;
import dev.teamuts.payment.persistence.order.mapper.OrderConverter;
import dev.teamuts.payment.persistence.order.repository.OrderRepository;
import dev.teamuts.shared.domain.annotation.PersistenceAdapter;
import java.util.Optional;
import lombok.RequiredArgsConstructor;

@PersistenceAdapter
@RequiredArgsConstructor
public class OrderReaderAdapter implements OrderReaderPort {
  private final OrderRepository orderRepository;
  private final OrderConverter orderConverter;

  @Override
  public Optional<Order> retrieveOrNullByUnique(ExternalOrderKey orderKey) {
    return orderRepository
        .findByExtOrderNumAndServiceType(orderKey.getExtOrderNum(), orderKey.getServiceType())
        .map(orderConverter::convertToDomainModel);
  }
}
