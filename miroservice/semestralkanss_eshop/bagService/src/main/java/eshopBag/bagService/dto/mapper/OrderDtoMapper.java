package eshopBag.bagService.dto.mapper;

import eshopBag.bagService.dto.OrderDto;
import eshopBag.bagService.dto.OrderItemDto;
import eshopBag.bagService.model.Order;
import eshopBag.bagService.model.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.math.BigDecimal;

@Mapper(componentModel = "spring")
public interface OrderDtoMapper {

    @Mapping(target = "status", expression = "java(order.getStatus().name())")
    @Mapping(target = "totalPrice", expression = "java(order.getTotalPrice())")
    OrderDto toDto(Order order);

    @Mapping(target = "subtotal", expression = "java(item.getSubtotal())")
    OrderItemDto itemToDto(OrderItem item);
}