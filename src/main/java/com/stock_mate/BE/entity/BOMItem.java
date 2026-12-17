package com.stock_mate.BE.entity;

import com.stock_mate.BE.enums.MaterialType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

/**
 * Định mức vật tư: lượng vật tư cần cho 1 sản phẩm.
 */
@Entity
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@Table(name = "BOMItem")
public class BOMItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int itemID;

    @ManyToOne
    @JoinColumn(name = "headerID")
    BOMHeader bomHeader;

    // Luôn là RAW_MATERIAL (không còn bán thành phẩm)
    @Enumerated(EnumType.STRING)
    MaterialType materialType;

    @ManyToOne
    @JoinColumn(name = "rmID")
    RawMaterial rawMaterial;

    // Hệ thống không còn dùng bán thành phẩm
//    @ManyToOne
//    @JoinColumn(name = "sfgID")
//    SemiFinishProduct semiFinishProduct;

    // Định mức trên 1 sản phẩm, cho phép số lẻ (vd: 0.1 thùng, 0.25 tấm)
    @Column(precision = 15, scale = 4, nullable = false)
    BigDecimal quantity;
    String unit;
    String note;

}
