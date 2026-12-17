package com.stock_mate.BE.dto.response;

import com.stock_mate.BE.enums.MaterialType;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class RequisitionResponse {
    String requisitionID;
    MaterialType type;
    BigDecimal quantity;
    String unit; //ký, cái, cuộn
    LocalDate createDate;
    LocalDate updateDate;
    String note;
    String userID;
    RawMaterialResponse rawMaterial;
//    SemiFinishProductResponse semiFinishProduct;
    OrderResponse order;
    ShortageResponse shortage;

}
