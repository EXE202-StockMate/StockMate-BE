package com.stock_mate.BE.repository;

import com.stock_mate.BE.entity.FinishProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FinishProductRepository extends JpaRepository<FinishProduct, String>,
        JpaSpecificationExecutor<FinishProduct> {
    boolean existsByCode(String code);
    Optional<FinishProduct> findByCode(String code);
}
