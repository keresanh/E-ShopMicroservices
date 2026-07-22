package eshopProduct.productService.dto.mapper;

import eshopProduct.productService.dto.RatingDto;
import eshopProduct.productService.model.Rating;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RatingDtoMapper {

    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "userId", source = "userId")
    RatingDto toDto(Rating rating);
}