package com.stock_mate.BE.dto.response;

import java.math.BigDecimal;

public record StockResponse(
        int stockID,
        String stockName,
        String image,
//        String rmID,
//        String fgID,
//        String sfgID,
        RawMaterialResponse rawMaterial,
        FinishProductResponse finishProduct,
//        SemiFinishProductResponse semiFinishProduct,
        BigDecimal quantity,
        String unit,
        String status
) {}
