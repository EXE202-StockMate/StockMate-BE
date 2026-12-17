package com.stock_mate.BE.entity;

import com.stock_mate.BE.enums.DimensionType;
import com.stock_mate.BE.enums.EntityStatus;
import com.stock_mate.BE.enums.RawMaterialCategory;
import com.stock_mate.BE.enums.RawMaterialType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Entity
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@Table(name = "RawMaterial")
public class RawMaterial {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String rmID;

    // Mã vật tư
    @Column(unique = true, nullable = false, length = 50)
    String code;

    // Tên vật tư
    @Column(nullable = false)
    String name;

    @Column(columnDefinition = "TEXT")
    String description;

    // 1 hình ảnh duy nhất (URL)
    String image;

    // Loại vật tư: vật tư cấu thành sản phẩm / vật tư đóng gói
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    RawMaterialType type;

    // Nhóm chất liệu (gỗ, ván MDF, mica, phụ kiện, sơn...)
    @Enumerated(EnumType.STRING)
    RawMaterialCategory category;

    // Loại ván MDF, vd: "MDF E2", "MDF chống ẩm"
    String mdfResource;

    // Loại mica, vd: "Mica Đài Loan", "Mica trong"
    String mica;

    // Kiểu kích thước: không có / 2 chiều / 3 chiều
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    DimensionType dimensionType;

    // Kích thước theo mm (TWO_D: height = null; NONE: cả 3 = null)
    @Column(precision = 10, scale = 2)
    BigDecimal length;
    @Column(precision = 10, scale = 2)
    BigDecimal width;
    @Column(precision = 10, scale = 2)
    BigDecimal height;

    // Độ dày (mm), cho phép số lẻ vd: 1.5mm
    @Column(precision = 8, scale = 2)
    BigDecimal thickness;

    // Đơn vị tính chuẩn trong kho: Tấm, Cái, Thùng, Lít, Kg...
    @Column(length = 20)
    String unit;

    // Trạng thái: Hoạt động - Ngừng hoạt động
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    EntityStatus status;

    LocalDate createDate;
    LocalDate updateDate;

    // Không còn dùng, thay bằng length/width/height
//    String dimension;

    @OneToMany(mappedBy = "rawMaterial")
    List<Stock> stocks;

//    @OneToMany(mappedBy = "rawMaterial", cascade = CascadeType.ALL, orphanRemoval = true)
//    @JsonManagedReference
//    List<RawMaterialMedia> mediaList;

    @PrePersist
    protected void onCreate() {
        this.createDate = LocalDate.now();
        this.updateDate = LocalDate.now();
        if (this.status == null) {
            this.status = EntityStatus.ACTIVE;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updateDate = LocalDate.now();
    }
}
