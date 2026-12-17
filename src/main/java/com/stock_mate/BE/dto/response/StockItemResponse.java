package com.stock_mate.BE.dto.response;

import java.math.BigDecimal;

public record StockItemResponse(
        long stockItemID,
        int stockID,
//        String rmID,
//        String fgID,
//        String sfgID,
        RawMaterialResponse rawMaterial,
        FinishProductResponse finishProduct,
//        SemiFinishProductResponse semiFinishProduct,
        BigDecimal quantity,
        String type,
        String createDate,
        String updateDate,
        String note,
        StockResponse stock,
        UserResponse user
) {
}
