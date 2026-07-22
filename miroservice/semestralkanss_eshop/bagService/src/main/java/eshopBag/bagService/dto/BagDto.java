package eshopBag.bagService.dto;

import java.util.List;

public record BagDto(
        Integer id,
        Integer customerId,
        List<BagItemDto> items,
        int totalQuantity,
        boolean temp
) {}