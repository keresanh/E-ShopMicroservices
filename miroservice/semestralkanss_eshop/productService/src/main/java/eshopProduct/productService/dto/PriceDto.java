package eshopProduct.productService.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PriceDto(
        Integer id,
        Integer productId,
        BigDecimal amount,
        LocalDateTime validFrom,
        LocalDateTime validTo,
        boolean sale
) {
}