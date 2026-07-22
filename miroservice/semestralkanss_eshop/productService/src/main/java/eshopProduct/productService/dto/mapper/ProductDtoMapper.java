package eshopProduct.productService.dto.mapper;

import eshopProduct.productService.dto.ProductDto;
import eshopProduct.productService.model.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProductDtoMapper {

    ProductDto toDto(Product product);

    @Mapping(target = "categories", ignore = true)
    @Mapping(target = "ratings", ignore = true)
    @Mapping(target = "prices", ignore = true)
    @Mapping(target = "stockItems", ignore = true)
    Product toEntity(ProductDto productDto);
}