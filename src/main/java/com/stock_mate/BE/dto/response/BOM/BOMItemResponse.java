package com.stock_mate.BE.dto.response.BOM;

import com.stock_mate.BE.dto.response.RawMaterialResponse;
import com.stock_mate.BE.enums.MaterialType;

import java.math.BigDecimal;

public record BOMItemResponse(
        int itemID,
        MaterialType materialType,
        RawMaterialResponse rawMaterial,
//        SemiFinishProductResponse semiFinishProduct,
        BigDecimal quantity,
        String unit,
        String note
) {
}
