package eshopProduct.productService.dto;

public record StockItemDto(
        Integer id,
        Integer productId,
        Integer quantity,
        String location
) {
}