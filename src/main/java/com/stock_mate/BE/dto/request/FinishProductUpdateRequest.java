package com.stock_mate.BE.dto.request;

import java.math.BigDecimal;

public record FinishProductUpdateRequest(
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
        String unit
) {
}
