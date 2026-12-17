package com.stock_mate.BE.dto.response.BOM;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.stock_mate.BE.dto.response.FinishProductResponse;

import java.time.LocalDate;
import java.util.List;

public record BOMResponse(
        String headerID,
        FinishProductResponse finishProduct,
        String note,
        @JsonFormat(pattern = "dd-MM-yyyy")
        LocalDate createdDate,
        @JsonFormat(pattern = "dd-MM-yyyy")
        LocalDate updateDate,
        List<BOMItemResponse> items
) {}
