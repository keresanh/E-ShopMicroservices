package eshopBag.bagService.dto.mapper;

import eshopBag.bagService.dto.PaymentDto;
import eshopBag.bagService.model.Payment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;


@Mapper(componentModel = "spring")
public interface PaymentDtoMapper {

    @Mapping(target = "orderId", source = "orderId")
    @Mapping(target = "paymentMethod", expression = "java(payment.getPaymentMethod().name())")
    PaymentDto toDto(Payment payment);
}