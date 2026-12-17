package com.stock_mate.BE.dto.request;

import com.stock_mate.BE.enums.MaterialType;

import java.math.BigDecimal;

public record RequisitionRequest(
    String materialID,
    MaterialType type,
    String unit,
    BigDecimal quantity,
    String note
) {
}
