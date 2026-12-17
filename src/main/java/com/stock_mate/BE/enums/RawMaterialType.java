package com.stock_mate.BE.enums;

/**
 * Vai trò sử dụng của vật tư.
 */
public enum RawMaterialType {
    COMPONENT("Vật tư cấu thành sản phẩm"),
    PACKAGING("Vật tư đóng gói");

    private final String displayName;

    RawMaterialType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
