package com.stock_mate.BE.repository;

import com.stock_mate.BE.entity.BOMHeader;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BOMHeaderRepository extends JpaRepository<BOMHeader, Integer>, JpaSpecificationExecutor<BOMHeader> {
  // Tìm BOM theo Finish Product ID (quan hệ 1-1)
  Optional<BOMHeader> findByFinishProduct_FgID(String fgID);

  // Tìm BOM theo mã sản phẩm (code)
  Optional<BOMHeader> findByFinishProduct_Code(String code);

  // Hệ thống không còn dùng bán thành phẩm
//  Optional<BOMHeader> findBySemiFinishProduct_SfgID(String sfgID);
//  List<BOMHeader> findAllBySemiFinishProduct_SfgID(String sfgID);
//  boolean existsBySemiFinishProduct_SfgID(String sfgID);

  // Kiểm tra BOM có tồn tại cho product không
  boolean existsByFinishProduct_FgID(String fgID);

  // Query phức tạp - tìm BOM có chứa raw material cụ thể
  @Query("SELECT DISTINCT bh FROM BOMHeader bh " +
          "JOIN bh.items bi " +
          "WHERE bi.rawMaterial.rmID = :rmID")
  List<BOMHeader> findBOMsContainingRawMaterial(@Param("rmID") String rmID);

//  @Query("SELECT DISTINCT bh FROM BOMHeader bh " +
//          "JOIN bh.items bi " +
//          "WHERE bi.semiFinishProduct.sfgID = :sfgID")
//  List<BOMHeader> findBOMsContainingSemiFinishProduct(@Param("sfgID") String sfgID);

  // Query - lấy BOM với items (fetch join để tránh N+1 problem)
  @Query("SELECT bh FROM BOMHeader bh " +
          "LEFT JOIN FETCH bh.items " +
          "WHERE bh.finishProduct.fgID = :fgID")
  Optional<BOMHeader> findByFinishProductWithItems(@Param("fgID") String fgID);
}
