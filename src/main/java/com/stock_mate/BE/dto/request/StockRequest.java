package com.stock_mate.BE.dto.request;

import java.math.BigDecimal;

public record StockRequest(
    String rmID,
    String fgID,
//    String sfgID,
    String stockName,
    BigDecimal quantity,
    String unit,
    String image,
    String note
    //đưa dung ve enum
    //StockStatus status
) {}
