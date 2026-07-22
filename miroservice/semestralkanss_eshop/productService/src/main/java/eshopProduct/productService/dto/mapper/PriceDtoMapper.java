package eshopProduct.productService.dto.mapper;

import eshopProduct.productService.dto.PriceDto;
import eshopProduct.productService.model.Price;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PriceDtoMapper {

    @Mapping(target = "productId", source = "product.id")
    PriceDto toDto(Price price);

    @Mapping(target = "product", ignore = true)
    Price toEntity(PriceDto dto);
}