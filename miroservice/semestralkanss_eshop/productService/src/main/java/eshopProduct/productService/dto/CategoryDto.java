package eshopProduct.productService.dto;

public record CategoryDto(
        Integer id,
        String name,
        Integer parentCategoryId
) {}
