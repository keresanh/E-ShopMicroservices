package eshopProduct.productService.dto;

import java.math.BigDecimal;
import java.util.List;

public record OrderDto(
        Integer id,
        int number,
        String status,
        Integer customerId,
        List<OrderItemDto> items,
        BigDecimal totalPrice
) {}
