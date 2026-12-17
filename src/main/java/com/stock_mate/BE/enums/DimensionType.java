package com.stock_mate.BE.enums;

/**
 * Kiểu kích thước của vật tư (đơn vị mm).
 * - NONE   : không đo kích thước (sơn, keo, đinh vít...)
 * - TWO_D  : dài x rộng
 * - THREE_D: dài x rộng x cao
 */
public enum DimensionType {
    NONE("Không có kích thước"),
    TWO_D("2 chiều (dài x rộng)"),
    THREE_D("3 chiều (dài x rộng x cao)");

    private final String displayName;

    DimensionType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
