package com.stock_mate.BE.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.stock_mate.BE.enums.EntityStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FinishProductResponse(
        String fgID,
        String code,
        String name,
        String description,
        String image,
        String variant,
        String color,
        String varnishType,
        BigDecimal length,
        BigDecimal width,
        BigDecimal height,
        Integer packagingQuantity,
        String packagingNote,
        String unit,
        @JsonFormat(pattern = "dd-MM-yyyy")
        LocalDate createDate,
        @JsonFormat(pattern = "dd-MM-yyyy")
        LocalDate updateDate,
        EntityStatus status
) {
}
