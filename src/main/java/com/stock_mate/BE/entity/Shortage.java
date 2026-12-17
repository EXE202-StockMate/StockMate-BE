package com.stock_mate.BE.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.stock_mate.BE.enums.MaterialType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Entity
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@Table(name = "Shortage")
public class Shortage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int shortageID;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "orderID")
    @JsonIgnore
    Order order;

    @Enumerated(EnumType.STRING)
    MaterialType materialType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rmID")
    RawMaterial rawMaterial;

    // Hệ thống không còn dùng bán thành phẩm
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "sfgID")
//    SemiFinishProduct semiFinishProduct;

    // Số lượng cần thiết cho đơn hàng
    @Column(nullable = false, precision = 15, scale = 4)
    BigDecimal requiredQuantity;

    // Số lượng hiện có trong kho
    @Column(nullable = false, precision = 15, scale = 4)
    BigDecimal availableQuantity;

    // Số lượng thiếu
    @Column(nullable = false, precision = 15, scale = 4)
    BigDecimal shortageQuantity;

    // Phần trăm thiếu (tính theo loại nguyên liệu)
    @Column(precision = 5, scale = 2)
    BigDecimal shortagePercentage;

    String unit;

    // Ghi chú
    @Column(columnDefinition = "TEXT")
    String note;

    @Column(nullable = false)
    LocalDate createDate;
    LocalDate updateDate;

    @PrePersist
    protected void onCreate() {
        createDate = LocalDate.now();

    }

    @PreUpdate
    protected void onUpdate() {
        updateDate = LocalDate.now();
    }

    //Tính số lượng thiếu và phần trăm thiếu
    public void calculateShortage() {
        if (requiredQuantity != null && availableQuantity != null) {
            shortageQuantity = requiredQuantity.subtract(availableQuantity).max(BigDecimal.ZERO);

            if (requiredQuantity.compareTo(BigDecimal.ZERO) > 0) {
                shortagePercentage = shortageQuantity
                        .multiply(BigDecimal.valueOf(100))
                        .divide(requiredQuantity, 2, RoundingMode.HALF_UP);
            }
        }
    }

    public String getMaterialName() {
        return rawMaterial != null ? rawMaterial.getName() : null;
    }

    public String getMaterialID() {
        return rawMaterial != null ? rawMaterial.getRmID() : null;
    }

    public boolean isShortage() {
        return shortageQuantity != null && shortageQuantity.compareTo(BigDecimal.ZERO) > 0;
    }

}
