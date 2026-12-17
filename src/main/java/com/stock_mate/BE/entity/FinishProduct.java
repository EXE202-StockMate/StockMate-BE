package com.stock_mate.BE.entity;

import com.stock_mate.BE.enums.EntityStatus;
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
@Table(name = "FinishProduct")
public class FinishProduct {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String fgID;

    // Mã sản phẩm
    @Column(unique = true, nullable = false, length = 50)
    String code;

    // Tên sản phẩm (tiếng Việt)
    @Column(nullable = false)
    String name;

    // Mô tả, vd: "Sản phẩm A đóng gói 10 sản phẩm trên 1 thùng"
    @Column(columnDefinition = "TEXT")
    String description;

    // 1 hình ảnh duy nhất (URL)
    String image;

    // Biến thể
    String variant;

    // Màu sắc
    String color;

    // Loại vecni
    String varnishType;

    // Kích thước theo mm
    @Column(precision = 10, scale = 2)
    BigDecimal length;
    @Column(precision = 10, scale = 2)
    BigDecimal width;
    @Column(precision = 10, scale = 2)
    BigDecimal height;

    // Đóng gói: số sản phẩm trên 1 thùng, vd: 10
    Integer packagingQuantity;
    // Ghi chú đóng gói (quy cách, loại thùng...)
    String packagingNote;

    // Đơn vị: Cái / Bộ
    @Column(length = 20)
    String unit;

    // Trạng thái: Hoạt động - Ngừng hoạt động
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    EntityStatus status;

    LocalDate createDate;
    LocalDate updateDate;

    // Không còn dùng
//    @Enumerated(EnumType.STRING)
//    FinishProductCategory category;
//    String dimension;

    @OneToMany(mappedBy = "finishProduct")
    List<Stock> stocks;

//    @OneToMany(mappedBy = "finishProduct", cascade = CascadeType.ALL, orphanRemoval = true)
//    @JsonManagedReference
//    List<FinishProductMedia> mediaList;

    // Mỗi sản phẩm chỉ có 1 BOM (quan hệ 1-1 được giữ ở phía BOMHeader.finishProduct).
    // Không map ngược ở đây để tránh Hibernate luôn eager-load BOM khi load danh sách sản phẩm.
//    @OneToMany(mappedBy = "finishProduct", cascade = CascadeType.ALL, orphanRemoval = true)
//    private List<BOMHeader> bomHeaders;

    @OneToMany(mappedBy = "finishProduct", cascade = CascadeType.ALL, orphanRemoval = true)
    List<OrderItem> orderItems;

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
