package com.stock_mate.BE.service;

import com.stock_mate.BE.dto.request.RawMaterialRequest;
import com.stock_mate.BE.dto.request.RawMaterialUpdateRequest;
import com.stock_mate.BE.dto.response.RawMaterialResponse;
import com.stock_mate.BE.entity.RawMaterial;
import com.stock_mate.BE.entity.Stock;
import com.stock_mate.BE.enums.DimensionType;
import com.stock_mate.BE.enums.EntityStatus;
import com.stock_mate.BE.enums.StockStatus;
import com.stock_mate.BE.exception.AppException;
import com.stock_mate.BE.exception.ErrorCode;
import com.stock_mate.BE.mapper.RawMaterialMapper;
import com.stock_mate.BE.repository.RawMaterialRepository;
import com.stock_mate.BE.repository.StockRepository;
import com.stock_mate.BE.service.filter.BaseSpecificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
public class RawMaterialService extends BaseSpecificationService<RawMaterial, RawMaterialResponse> {

    @Autowired
    RawMaterialRepository rawMaterialRepository;
    @Autowired
    RawMaterialMapper rawMaterialMapper;
    @Autowired
    StockRepository stockRepository;
    @Autowired
    CloudinaryService cloudinaryService;

    @Override
    protected JpaSpecificationExecutor<RawMaterial> getRepository() {
        return rawMaterialRepository;
    }

    @Override
    protected Function<RawMaterial, RawMaterialResponse> getMapper() {
        return rawMaterialMapper::toDto;
    }

    @Override
    protected Specification<RawMaterial> buildSpecification(String searchTerm) {
        return (root, query, cb) -> {
            if (searchTerm == null || searchTerm.trim().isEmpty()) {
                return cb.conjunction();
            }
            String searchPattern = "%" + searchTerm.trim().toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(cb.coalesce(root.get("code"), "")), searchPattern),
                    cb.like(cb.lower(cb.coalesce(root.get("name"), "")), searchPattern),
                    cb.like(cb.lower(cb.coalesce(root.get("description"), "")), searchPattern),
                    cb.like(cb.lower(cb.coalesce(root.get("mdfResource"), "")), searchPattern),
                    cb.like(cb.lower(cb.coalesce(root.get("mica"), "")), searchPattern),
                    cb.like(cb.lower(cb.coalesce(root.get("unit"), "")), searchPattern),
                    cb.like(cb.lower(root.get("category").as(String.class)), searchPattern),
                    cb.like(cb.lower(root.get("type").as(String.class)), searchPattern),
                    cb.like(cb.lower(root.get("status").as(String.class)), searchPattern),
                    cb.like(cb.lower(root.get("rmID")), searchPattern)
            );
        };
    }

    @Transactional
    public boolean deleteRawMaterial(String rmID) {
        RawMaterial rm = rawMaterialRepository.findById(rmID)
                .orElseThrow(() -> new AppException(ErrorCode.RAW_MATERIAL_NOT_FOUND, "Không tìm thấy vật tư với ID: " + rmID));
        rm.setStatus(EntityStatus.INACTIVE);
        rawMaterialRepository.save(rm);

        List<Stock> stocks = stockRepository.findByRawMaterial_RmID(rmID);
        for (Stock stock : stocks) {
            stock.setQuantity(BigDecimal.ZERO);
            stock.setStatus(StockStatus.INACTIVE);
            stockRepository.save(stock);
        }
        return true;
    }

    @Transactional
    public RawMaterialResponse createRawMaterial(RawMaterialRequest request) {
        if (!StringUtils.hasText(request.code())) {
            throw new AppException(ErrorCode.PRODUCT_CODE_REQUIRED, "Mã vật tư không được để trống");
        }
        if (rawMaterialRepository.existsByCode(request.code().trim())) {
            throw new AppException(ErrorCode.PRODUCT_CODE_EXISTS, "Mã vật tư đã tồn tại: " + request.code());
        }
        if (!StringUtils.hasText(request.name())) {
            throw new AppException(ErrorCode.PRODUCT_NAME_REQUIRED, "Tên vật tư không được để trống");
        }
        if (request.type() == null) {
            throw new AppException(ErrorCode.RAW_MATERIAL_TYPE_REQUIRED, "Loại vật tư (COMPONENT / PACKAGING) không được để trống");
        }

        RawMaterial raw = rawMaterialMapper.toEntity(request);
        raw.setCode(request.code().trim());
        raw.setStatus(EntityStatus.ACTIVE);
        if (!StringUtils.hasText(raw.getUnit())) {
            raw.setUnit("Cái");
        }
        normalizeDimensions(raw);

        // Lưu raw material trước rồi mới tạo stock
        RawMaterial savedRaw = rawMaterialRepository.save(raw);

        // Tạo mới stock sau khi tạo raw material
        Stock stock = new Stock();
        stock.setQuantity(BigDecimal.ZERO);
        stock.setRawMaterial(savedRaw);
        stock.setUnit(savedRaw.getUnit());
        stock.setStatus(StockStatus.ACTIVE);
        stockRepository.save(stock);

        return rawMaterialMapper.toDto(savedRaw);
    }

    @Transactional
    public RawMaterialResponse updateRawMaterial(RawMaterialUpdateRequest request) {
        RawMaterial raw = rawMaterialRepository.findById(request.rmID())
                .orElseThrow(() -> new AppException(ErrorCode.RAW_MATERIAL_NOT_FOUND, "Không tìm thấy vật tư với ID: " + request.rmID()));

        if (StringUtils.hasText(request.code()) && !Objects.equals(raw.getCode(), request.code().trim())) {
            if (rawMaterialRepository.existsByCode(request.code().trim())) {
                throw new AppException(ErrorCode.PRODUCT_CODE_EXISTS, "Mã vật tư đã tồn tại: " + request.code());
            }
            raw.setCode(request.code().trim());
        }
        if (StringUtils.hasText(request.name()) && !Objects.equals(raw.getName(), request.name())) {
            raw.setName(request.name());
        }
        if (StringUtils.hasText(request.description()) && !Objects.equals(raw.getDescription(), request.description())) {
            raw.setDescription(request.description());
        }
        if (StringUtils.hasText(request.image()) && !Objects.equals(raw.getImage(), request.image())) {
            raw.setImage(request.image());
        }
        if (request.type() != null && !Objects.equals(raw.getType(), request.type())) {
            raw.setType(request.type());
        }
        if (request.category() != null && !Objects.equals(raw.getCategory(), request.category())) {
            raw.setCategory(request.category());
        }
        if (request.mdfResource() != null && !Objects.equals(raw.getMdfResource(), request.mdfResource())) {
            raw.setMdfResource(request.mdfResource());
        }
        if (request.mica() != null && !Objects.equals(raw.getMica(), request.mica())) {
            raw.setMica(request.mica());
        }
        if (request.dimensionType() != null && !Objects.equals(raw.getDimensionType(), request.dimensionType())) {
            raw.setDimensionType(request.dimensionType());
        }
        if (request.length() != null && !Objects.equals(raw.getLength(), request.length())) {
            raw.setLength(request.length());
        }
        if (request.width() != null && !Objects.equals(raw.getWidth(), request.width())) {
            raw.setWidth(request.width());
        }
        if (request.height() != null && !Objects.equals(raw.getHeight(), request.height())) {
            raw.setHeight(request.height());
        }
        if (request.thickness() != null && !Objects.equals(raw.getThickness(), request.thickness())) {
            raw.setThickness(request.thickness());
        }
        if (StringUtils.hasText(request.unit()) && !Objects.equals(raw.getUnit(), request.unit())) {
            raw.setUnit(request.unit());
        }
        if (request.status() != null && !Objects.equals(raw.getStatus(), request.status())) {
            raw.setStatus(request.status());
        }

        normalizeDimensions(raw);
        raw.setUpdateDate(LocalDate.now());

        return rawMaterialMapper.toDto(rawMaterialRepository.save(raw));
    }

    private void normalizeDimensions(RawMaterial raw) {
        if (raw.getDimensionType() == DimensionType.NONE) {
            raw.setLength(null);
            raw.setWidth(null);
            raw.setHeight(null);
        } else if (raw.getDimensionType() == DimensionType.TWO_D) {
            raw.setHeight(null);
        }
    }

    public RawMaterialResponse findById(String rmID) {
        RawMaterial raw = rawMaterialRepository.findById(rmID)
                .orElseThrow(() -> new AppException(ErrorCode.RAW_MATERIAL_NOT_FOUND, "Không tìm thấy vật tư với ID: " + rmID));
        return rawMaterialMapper.toDto(raw);
    }

    // Hàm sắp xếp
    private Sort createSort(String[] sort) {
        if (sort.length > 1) {
            String sortField = sort[0];
            String sortDirection = sort[1];
            return Sort.by(sortDirection.equalsIgnoreCase("desc") ?
                    Sort.Direction.DESC : Sort.Direction.ASC, sortField);
        }
        return Sort.by(Sort.Direction.ASC, "name");
    }

}
