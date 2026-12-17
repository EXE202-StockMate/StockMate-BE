package com.stock_mate.BE.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.util.List;

/**
 * Định mức sản phẩm (BOM header). Mỗi FinishProduct chỉ có đúng 1 BOM.
 */
@Entity
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@Table(name = "BOMHeader")
public class BOMHeader {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int headerID;

    // Quan hệ 1-1: unique đảm bảo mỗi sản phẩm chỉ có 1 BOM
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fgID", unique = true, nullable = false)
    FinishProduct finishProduct;

    // Hệ thống không còn dùng bán thành phẩm
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "sfgID")
//    SemiFinishProduct semiFinishProduct;

    @Column(columnDefinition = "TEXT")
    String note;

    LocalDate createDate;
    LocalDate updateDate;

    @OneToMany(mappedBy = "bomHeader", cascade = CascadeType.ALL, orphanRemoval = true)
    List<BOMItem> items;

    @PrePersist
    protected void onCreate() {
        this.createDate = LocalDate.now();
        this.updateDate = LocalDate.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updateDate = LocalDate.now();
    }
}
