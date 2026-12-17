package com.stock_mate.BE.enums;

/**
 * Trạng thái dùng chung cho FinishProduct và RawMaterial.
 */
public enum EntityStatus {
    ACTIVE("Hoạt động"),
    INACTIVE("Ngừng hoạt động");

    private final String displayName;

    EntityStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
