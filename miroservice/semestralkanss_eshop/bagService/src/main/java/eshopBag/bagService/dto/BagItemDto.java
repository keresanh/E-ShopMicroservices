package eshopBag.bagService.dto;

public record BagItemDto(
        Integer id,
        Integer productId,
        int amount
) {}