package com.stock_mate.BE.dto.request;

import com.stock_mate.BE.enums.DimensionType;
import com.stock_mate.BE.enums.EntityStatus;
import com.stock_mate.BE.enums.RawMaterialCategory;
import com.stock_mate.BE.enums.RawMaterialType;

import java.math.BigDecimal;

public record RawMaterialUpdateRequest(
        String rmID,
        String code,
        String name,
        String description,
        String image,
        RawMaterialType type,
        RawMaterialCategory category,
        String mdfResource,
        String mica,
        DimensionType dimensionType,
        BigDecimal length,
        BigDecimal width,
        BigDecimal height,
        BigDecimal thickness,
        String unit,
        EntityStatus status
) {
}
