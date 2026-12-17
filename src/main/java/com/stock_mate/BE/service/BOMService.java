package com.stock_mate.BE.service;

import com.stock_mate.BE.dto.request.BOM.BOMCreateRequest;
import com.stock_mate.BE.dto.request.BOM.BOMItemRequest;
import com.stock_mate.BE.dto.request.BOM.BOMUpdateRequest;
import com.stock_mate.BE.dto.response.BOM.*;
import com.stock_mate.BE.entity.*;
import com.stock_mate.BE.enums.MaterialType;
import com.stock_mate.BE.exception.AppException;
import com.stock_mate.BE.exception.ErrorCode;
import com.stock_mate.BE.mapper.BOMMapper;
import com.stock_mate.BE.repository.*;
import com.stock_mate.BE.service.filter.BaseSpecificationService;
import jakarta.persistence.criteria.JoinType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class BOMService extends BaseSpecificationService<BOMHeader, BOMResponse> {

    @Autowired
    private BOMHeaderRepository bomRepository;
    @Autowired
    private BOMItemRepository bomItemRepository;
    @Autowired
    private FinishProductRepository finishProductRepository;
    @Autowired
    private RawMaterialRepository rawMaterialRepository;
    // Hệ thống không còn dùng bán thành phẩm
//    @Autowired
//    private SemiFinishProductRepository semiFinishProductRepository;
    @Autowired
    private BOMMapper bomMapper;

    @Transactional
    public BOMResponse createBOM(BOMCreateRequest request) {
        // Kiểm tra finish product tồn tại
        FinishProduct finishProduct = finishProductRepository.findById(request.finishProductId())
                .orElseThrow(() -> new AppException(ErrorCode.FINISH_PRODUCT_NOT_FOUND,
                        "Không tìm thấy sản phẩm với ID: " + request.finishProductId()));

        // Kiểm tra BOM đã tồn tại chưa (quan hệ 1-1: mỗi sản phẩm chỉ có 1 BOM)
        if (bomRepository.existsByFinishProduct_FgID(request.finishProductId())) {
            throw new AppException(ErrorCode.BOM_ALREADY_EXISTS,
                    "BOM đã tồn tại cho sản phẩm này");
        }

        // Tạo BOM Header
        BOMHeader bomHeader = new BOMHeader();
        bomHeader.setFinishProduct(finishProduct);
        bomHeader.setNote(request.note());

        BOMHeader savedBOM = bomRepository.save(bomHeader);

        // Tạo BOM Items
        List<BOMItem> bomItems = request.items() == null ? List.of() : request.items().stream()
                .map(itemReq -> createBOMItem(itemReq, savedBOM))
                .collect(Collectors.toList());

        bomItemRepository.saveAll(bomItems);
        savedBOM.setItems(bomItems);

        return bomMapper.toDto(savedBOM);
    }

    @Transactional
    public BOMResponse updateBOM(int bomId, BOMUpdateRequest request) {
        BOMHeader bomHeader = bomRepository.findById(bomId)
                .orElseThrow(() -> new AppException(ErrorCode.BOM_NOT_FOUND,
                        "Không tìm thấy BOM với ID: " + bomId));

        if (request.note() != null) {
            bomHeader.setNote(request.note());
        }

        // Xóa từng item ra khỏi collection hiện tại
        bomHeader.getItems().clear();

        // Flush để Hibernate xóa các item cũ trong db
        bomItemRepository.flush();

        // Tạo items mới và thêm vào collection hiện tại
        if (request.items() != null) {
            List<BOMItem> newItems = request.items().stream()
                    .map(itemReq -> createBOMItem(itemReq, bomHeader))
                    .collect(Collectors.toList());
            bomHeader.getItems().addAll(newItems);
        }

        BOMHeader updated = bomRepository.save(bomHeader);
        return bomMapper.toDto(updated);
    }

    public BOMResponse getBOMById(int bomId) {
        BOMHeader bomHeader = bomRepository.findById(bomId)
                .orElseThrow(() -> new AppException(ErrorCode.BOM_NOT_FOUND,
                        "Không tìm thấy BOM với ID: " + bomId));
        return bomMapper.toDto(bomHeader);
    }

    public Map<String, BigDecimal> calculateMaterialRequirement(String productId, int orderQuantity) {
        Optional<BOMHeader> bomOpt = bomRepository.findByFinishProduct_FgID(productId);
        if (bomOpt.isEmpty()) {
            throw new AppException(ErrorCode.BOM_NOT_FOUND, "BOM không tồn tại cho sản phẩm hoàn thiện: " + productId);
        }

        BOMHeader bom = bomOpt.get();
        Map<String, BigDecimal> requirements = new HashMap<>();
        BigDecimal qty = BigDecimal.valueOf(orderQuantity);

        for (BOMItem item : bom.getItems()) {
            if (item.getRawMaterial() == null) {
                continue;
            }
            String materialId = item.getRawMaterial().getRmID();
            BigDecimal totalRequired = item.getQuantity().multiply(qty);
            requirements.merge(materialId, totalRequired, BigDecimal::add);
        }

        return requirements;
    }

    private BOMItem createBOMItem(BOMItemRequest request, BOMHeader bomHeader) {
        if (request.quantity() == null || request.quantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new AppException(ErrorCode.INVALID_QUANTITY, "Số lượng định mức vật tư phải lớn hơn 0");
        }

        MaterialType type = request.materialType() != null ? request.materialType() : MaterialType.RAW_MATERIAL;
        if (type != MaterialType.RAW_MATERIAL) {
            throw new AppException(ErrorCode.INVALID_MATERIAL_TYPE,
                    "Hệ thống chỉ hỗ trợ định mức vật tư (RAW_MATERIAL)");
        }

        RawMaterial rawMaterial = rawMaterialRepository.findById(request.materialId())
                .orElseThrow(() -> new AppException(ErrorCode.RAW_MATERIAL_NOT_FOUND,
                        "Không tìm thấy nguyên liệu: " + request.materialId()));

        BOMItem item = new BOMItem();
        item.setBomHeader(bomHeader);
        item.setMaterialType(MaterialType.RAW_MATERIAL);
        item.setRawMaterial(rawMaterial);
        item.setQuantity(request.quantity());
        item.setUnit(StringUtils.hasText(request.unit()) ? request.unit() : rawMaterial.getUnit());
        item.setNote(request.note());

        return item;
    }

    @Override
    protected JpaSpecificationExecutor<BOMHeader> getRepository() {
        return bomRepository;
    }

    @Override
    protected Function<BOMHeader, BOMResponse> getMapper() {
        return bomMapper::toDto;
    }

    @Override
    protected Specification<BOMHeader> buildSpecification(String searchTerm) {
        return (root, query, cb) -> {
            if (searchTerm == null || searchTerm.trim().isEmpty()) {
                return cb.conjunction();
            }

            if (query != null) {
                query.distinct(true);
            }

            String searchPattern = "%" + searchTerm.trim().toLowerCase() + "%";

            var itemsJoin = root.join("items", JoinType.LEFT);
            var rawMaterialJoin = itemsJoin.join("rawMaterial", JoinType.LEFT);

            return cb.or(
                    cb.like(cb.lower(root.get("finishProduct").get("fgID")), searchPattern),
                    cb.like(cb.lower(cb.coalesce(root.get("finishProduct").get("code"), "")), searchPattern),
                    cb.like(cb.lower(cb.coalesce(root.get("finishProduct").get("name"), "")), searchPattern),
                    cb.like(cb.lower(cb.coalesce(rawMaterialJoin.get("rmID"), "")), searchPattern),
                    cb.like(cb.lower(cb.coalesce(rawMaterialJoin.get("code"), "")), searchPattern),
                    cb.like(cb.lower(cb.coalesce(rawMaterialJoin.get("name"), "")), searchPattern),
                    cb.like(cb.lower(cb.coalesce(root.get("note"), "")), searchPattern)
            );
        };
    }

    public void deleteBOM(int bomId) {
        BOMHeader bomHeader = bomRepository.findById(bomId)
                .orElseThrow(() -> new AppException(ErrorCode.BOM_NOT_FOUND,
                        "Không tìm thấy BOM với ID: " + bomId));
        bomRepository.delete(bomHeader);
    }
}
