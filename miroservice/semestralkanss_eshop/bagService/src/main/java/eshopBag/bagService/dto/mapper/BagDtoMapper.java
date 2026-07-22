package eshopBag.bagService.dto.mapper;

import eshopBag.bagService.dto.BagDto;
import eshopBag.bagService.dto.BagItemDto;
import eshopBag.bagService.model.Bag;
import eshopBag.bagService.model.BagItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BagDtoMapper {

    @Mapping(target = "items", source = "bagItems")
    @Mapping(target = "totalQuantity", expression = "java(bag.getTotalQuantity())")
    BagDto toDto(Bag bag);

    @Mapping(target = "id", source = "id")
    @Mapping(target = "productId", source = "productId")
    @Mapping(target = "amount", source = "amount")
    BagItemDto itemToDto(BagItem bagItem);
}