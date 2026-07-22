package eshopProduct.productService.dto.mapper;

import eshopProduct.productService.dto.StockItemDto;
import eshopProduct.productService.model.StockItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface StockItemDtoMapper {

    @Mapping(target = "productId", source = "product.id")
    StockItemDto toDto(StockItem stockItem);

    @Mapping(target = "product", ignore = true)
    StockItem toEntity(StockItemDto dto);
}