package eshopProduct.productService.dto;

import java.math.BigDecimal;

public record OrderItemDto(
        Integer id,
        Integer productId,
        String productName,
        int amount,
        BigDecimal price,
        BigDecimal subtotal // price * amount
) {}
