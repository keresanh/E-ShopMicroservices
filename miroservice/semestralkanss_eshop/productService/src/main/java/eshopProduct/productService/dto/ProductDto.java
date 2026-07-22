package eshopProduct.productService.dto;

public record ProductDto(
        Integer id,
        String name,
        String description,
        String imageUrl,
        int size,
        String type
) {
}