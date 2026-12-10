package dev.teamuts.payment.app.api.dto;

import dev.teamuts.payment.domain.order.constant.AppServiceType;
import dev.teamuts.payment.domain.order.dto.PayOrderCommand;
import dev.teamuts.shared.domain.model.Money;
import dev.teamuts.shared.domain.model.Point;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(
    componentModel = MappingConstants.ComponentModel.SPRING,
    injectionStrategy = InjectionStrategy.CONSTRUCTOR,
    unmappedTargetPolicy = ReportingPolicy.ERROR,
    imports = {Money.class, Point.class})
public interface OrderDtoMapper {
  @Mapping(
      target = "totalAmount",
      expression = "java(Money.of(request.totalAmount(), request.currency()))")
  @Mapping(
      target = "pointAmount",
      expression = "java(Point.of(request.pointAmount(), request.currency()))")
  PayOrderCommand of(PayOrderRequestDto request, AppServiceType serviceType);
}
