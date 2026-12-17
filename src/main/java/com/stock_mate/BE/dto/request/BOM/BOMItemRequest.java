package com.stock_mate.BE.dto.request.BOM;

import com.stock_mate.BE.enums.MaterialType;

import java.math.BigDecimal;

public record BOMItemRequest(
        MaterialType materialType,
        String materialId, // rawMaterialId
        BigDecimal quantity,
        String unit,
        String note
) {}
