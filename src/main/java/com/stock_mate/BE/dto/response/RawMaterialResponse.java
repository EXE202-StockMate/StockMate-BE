package com.stock_mate.BE.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.stock_mate.BE.enums.DimensionType;
import com.stock_mate.BE.enums.EntityStatus;
import com.stock_mate.BE.enums.RawMaterialCategory;
import com.stock_mate.BE.enums.RawMaterialType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RawMaterialResponse(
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
        @JsonFormat(pattern = "dd-MM-yyyy")
        LocalDate createDate,
        @JsonFormat(pattern = "dd-MM-yyyy")
        LocalDate updateDate,
        EntityStatus status
) {
}
