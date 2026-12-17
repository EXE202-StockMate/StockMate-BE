package com.stock_mate.BE.mapper;

import com.stock_mate.BE.dto.response.StockItemResponse;
import com.stock_mate.BE.entity.StockItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring",
        uses = {RawMaterialMapper.class, FinishProductMapper.class, StockMapper.class, UserMapper.class})
public interface StockItemMapper {

    @Mapping(source = "stock.stockID", target = "stockID")
    StockItemResponse toDto(StockItem stockItem);
}
