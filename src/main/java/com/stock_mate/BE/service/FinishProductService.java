package com.stock_mate.BE.service;

import com.stock_mate.BE.dto.request.FinishProductRequest;
import com.stock_mate.BE.dto.request.FinishProductUpdateRequest;
import com.stock_mate.BE.dto.response.FinishProductResponse;
import com.stock_mate.BE.entity.FinishProduct;
import com.stock_mate.BE.entity.Stock;
import com.stock_mate.BE.enums.EntityStatus;
import com.stock_mate.BE.enums.StockStatus;
import com.stock_mate.BE.exception.AppException;
import com.stock_mate.BE.exception.ErrorCode;
import com.stock_mate.BE.mapper.FinishProductMapper;
import com.stock_mate.BE.repository.BOMHeaderRepository;
import com.stock_mate.BE.repository.FinishProductRepository;
import com.stock_mate.BE.repository.StockRepository;
import com.stock_mate.BE.service.filter.BaseSpecificationService;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;

@Slf4j
@Service
@RequiredArgsConstructor
public class FinishProductService extends BaseSpecificationService<FinishProduct, FinishProductResponse> {
    @Autowired
    FinishProductRepository finishProductRepository;
    @Autowired
    FinishProductMapper finishProductMapper;
    @Autowired
    CloudinaryService cloudinaryService;
    @Autowired
    private StockRepository stockRepository;
    @Autowired
    private BOMHeaderRepository bomHeaderRepository;

    @Override
    protected JpaSpecificationExecutor<FinishProduct> getRepository() {
        return finishProductRepository;
    }

    @Override
    protected Function<FinishProduct, FinishProductResponse> getMapper() {
        return finishProductMapper::toDto;
    }

    @Override
    protected Specification<FinishProduct> buildSpecification(String searchTerm) {
        return (root, query, cb) -> {
            String keyword = "";
            EntityStatus statusValue = EntityStatus.ACTIVE;

            if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                log.info("search:{}", searchTerm);
                String[] parts = searchTerm.split(",", 2);
                if (parts.length == 2) {
                    EntityStatus parsed = parseEntityStatus(parts[0].trim());
                    if (parsed != null) {
                        statusValue = parsed;
                        keyword = parts[1].trim();
                    } else {
                        keyword = searchTerm.trim();
                    }
                } else {
                    EntityStatus parsed = parseEntityStatus(parts[0].trim());
                    if (parsed != null) {
                        statusValue = parsed;
                    } else {
                        keyword = parts[0].trim();
                    }
                }
            }

            Predicate keywordPredicate = keyword.isEmpty()
                    ? cb.conjunction()
                    : getPredicate(keyword, root, cb);

            log.info("status after:{}", statusValue);
            Predicate statusPredicate = cb.equal(root.get("status"), statusValue);

            return cb.and(keywordPredicate, statusPredicate);
        };
    }

    private EntityStatus parseEntityStatus(String value) {
        if ("1".equals(value) || "ACTIVE".equalsIgnoreCase(value)) {
            return EntityStatus.ACTIVE;
        }
        if ("0".equals(value) || "INACTIVE".equalsIgnoreCase(value)) {
            return EntityStatus.INACTIVE;
        }
        return null;
    }

    private Predicate getPredicate(String searchTerm, Root<FinishProduct> root, CriteriaBuilder cb) {
        String searchPattern = "%" + searchTerm.toLowerCase() + "%";
        return cb.or(
                cb.like(cb.lower(cb.coalesce(root.get("code"), "")), searchPattern),
                cb.like(cb.lower(cb.coalesce(root.get("name"), "")), searchPattern),
                cb.like(cb.lower(cb.coalesce(root.get("description"), "")), searchPattern),
                cb.like(cb.lower(cb.coalesce(root.get("variant"), "")), searchPattern),
                cb.like(cb.lower(cb.coalesce(root.get("color"), "")), searchPattern),
                cb.like(cb.lower(cb.coalesce(root.get("varnishType"), "")), searchPattern),
                cb.like(cb.lower(root.get("fgID")), searchPattern)
        );
    }

    @Transactional
    public FinishProductResponse createFinishProduct(FinishProductRequest request) {
        if (!StringUtils.hasText(request.code())) {
            throw new AppException(ErrorCode.PRODUCT_CODE_REQUIRED, "Mã thành phẩm không được để trống");
        }
        if (finishProductRepository.existsByCode(request.code().trim())) {
            throw new AppException(ErrorCode.PRODUCT_CODE_EXISTS, "Mã thành phẩm đã tồn tại: " + request.code());
        }
        if (!StringUtils.hasText(request.name())) {
            throw new AppException(ErrorCode.PRODUCT_NAME_REQUIRED, "Tên thành phẩm không được để trống");
        }

        FinishProduct fp = finishProductMapper.toEntity(request);
        fp.setCode(request.code().trim());
        fp.setStatus(EntityStatus.ACTIVE);
        if (!StringUtils.hasText(fp.getUnit())) {
            fp.setUnit("Cái");
        }

        FinishProduct savedFinish = finishProductRepository.save(fp);

        // Tạo mới stock sau khi tạo finish product
        Stock stock = new Stock();
        stock.setQuantity(BigDecimal.ZERO);
        stock.setFinishProduct(savedFinish);
        stock.setUnit(savedFinish.getUnit());
        stock.setStatus(StockStatus.ACTIVE);
        stockRepository.save(stock);

        return finishProductMapper.toDto(savedFinish);
    }

    @Transactional
    public FinishProductResponse updateFinishProduct(FinishProductUpdateRequest ureq) {
        FinishProduct fp = finishProductRepository.findById(ureq.fgID())
                .orElseThrow(() -> new AppException(ErrorCode.FINISH_PRODUCT_NOT_FOUND));
        if (EntityStatus.INACTIVE == fp.getStatus()) {
            throw new AppException(ErrorCode.FINISH_PRODUCT_ARCHIVED, "Thành phẩm với id: " + ureq.fgID() + " đã bị vô hiệu hóa. Không thể thao tác.");
        }
        if (StringUtils.hasText(ureq.code()) && !Objects.equals(fp.getCode(), ureq.code().trim())) {
            if (finishProductRepository.existsByCode(ureq.code().trim())) {
                throw new AppException(ErrorCode.PRODUCT_CODE_EXISTS, "Mã thành phẩm đã tồn tại: " + ureq.code());
            }
            fp.setCode(ureq.code().trim());
        }
        if (StringUtils.hasText(ureq.name()) && !Objects.equals(fp.getName(), ureq.name())) {
            fp.setName(ureq.name());
        }
        if (StringUtils.hasText(ureq.description()) && !Objects.equals(fp.getDescription(), ureq.description())) {
            fp.setDescription(ureq.description());
        }
        if (StringUtils.hasText(ureq.image()) && !Objects.equals(fp.getImage(), ureq.image())) {
            fp.setImage(ureq.image());
        }
        if (ureq.variant() != null && !Objects.equals(fp.getVariant(), ureq.variant())) {
            fp.setVariant(ureq.variant());
        }
        if (ureq.color() != null && !Objects.equals(fp.getColor(), ureq.color())) {
            fp.setColor(ureq.color());
        }
        if (ureq.varnishType() != null && !Objects.equals(fp.getVarnishType(), ureq.varnishType())) {
            fp.setVarnishType(ureq.varnishType());
        }
        if (ureq.length() != null && !Objects.equals(fp.getLength(), ureq.length())) {
            fp.setLength(ureq.length());
        }
        if (ureq.width() != null && !Objects.equals(fp.getWidth(), ureq.width())) {
            fp.setWidth(ureq.width());
        }
        if (ureq.height() != null && !Objects.equals(fp.getHeight(), ureq.height())) {
            fp.setHeight(ureq.height());
        }
        if (ureq.packagingQuantity() != null && !Objects.equals(fp.getPackagingQuantity(), ureq.packagingQuantity())) {
            fp.setPackagingQuantity(ureq.packagingQuantity());
        }
        if (ureq.packagingNote() != null && !Objects.equals(fp.getPackagingNote(), ureq.packagingNote())) {
            fp.setPackagingNote(ureq.packagingNote());
        }
        if (StringUtils.hasText(ureq.unit()) && !Objects.equals(fp.getUnit(), ureq.unit())) {
            fp.setUnit(ureq.unit());
        }
        return finishProductMapper.toDto(finishProductRepository.save(fp));
    }

    @Transactional
    public FinishProductResponse updateStatus(String id, EntityStatus status) {
        if (status == null) {
            throw new AppException(ErrorCode.FINISH_PRODUCT_INVALID_STATUS,
                    "Trạng thái không hợp lệ. Chỉ chấp nhận ACTIVE hoặc INACTIVE");
        }
        FinishProduct fp = finishProductRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.FINISH_PRODUCT_NOT_FOUND, "Không tìm thấy thành phẩm với id: " + id));
        // Nếu fg có order => không thể disable
        if (EntityStatus.INACTIVE == status && fp.getOrderItems() != null && !fp.getOrderItems().isEmpty()) {
            throw new AppException(ErrorCode.FINISH_PRODUCT_IN_USE, "Thành phẩm với id: " + id + " đang được sử dụng trong Đơn hàng. Không thể vô hiệu hóa");
        }
        // Trùng status
        if (status == fp.getStatus()) {
            throw new AppException(ErrorCode.FINISH_PRODUCT_STATUS_NON_CHANGE,
                    "Thành phẩm với id: " + id + " đã có sẵn trạng thái: " + fp.getStatus().name() + ". Kiểm tra lại.");
        }
        fp.setStatus(status);
        // Tìm stock của fg
        List<Stock> stocks = stockRepository.findByFinishProduct_FgID(id);
        if (stocks == null || stocks.isEmpty()) {
            throw new AppException(ErrorCode.STOCK_NOT_FOUND, "Không tìm thấy stock cho thành phẩm " + id);
        }
        for (Stock stock : stocks) {
            if (status == EntityStatus.INACTIVE) {
                stock.setQuantity(BigDecimal.ZERO);
            }
            stock.setStatus(status == EntityStatus.INACTIVE ? StockStatus.INACTIVE : StockStatus.ACTIVE);
            stockRepository.save(stock);
        }
        return finishProductMapper.toDto(finishProductRepository.save(fp));
    }

    @Transactional
    public boolean deleteFinishProduct(String fgID) throws IOException {
        FinishProduct fp = finishProductRepository.findById(fgID)
                .orElseThrow(() -> new AppException(ErrorCode.FINISH_PRODUCT_NOT_FOUND, "Không tìm thấy thành phẩm với id: " + fgID));
        if (fp.getOrderItems() != null && !fp.getOrderItems().isEmpty()) {
            throw new AppException(ErrorCode.FINISH_PRODUCT_IN_USE, "Thành phẩm với id: " + fgID + " đang được sử dụng trong Đơn hàng. Không thể xóa");
        }
        // Xóa BOM 1-1 nếu có
        bomHeaderRepository.findByFinishProduct_FgID(fgID).ifPresent(bomHeaderRepository::delete);

        // Xóa ảnh nếu cần
        deleteFPImages(fgID);

        // Tìm stock cho fg => delete
        List<Stock> stocks = stockRepository.findByFinishProduct_FgID(fgID);
        if (stocks == null || stocks.isEmpty()) {
            throw new AppException(ErrorCode.STOCK_NOT_FOUND, "Không tìm thấy stock cho thành phẩm " + fgID);
        }
        for (Stock stock : stocks) {
            stockRepository.deleteById(stock.getStockID());
        }
        finishProductRepository.delete(fp);
        return true;
    }

    public FinishProductResponse getFinishProductById(String finishProductId) {
        FinishProduct finishProduct = finishProductRepository.findById(finishProductId)
                .orElseThrow(() -> new AppException(ErrorCode.FINISH_PRODUCT_NOT_FOUND, "Không tìm thấy thành phẩm với id: " + finishProductId));
        return finishProductMapper.toDto(finishProduct);
    }

    // Xóa hình ảnh của sản phẩm theo id
    @Transactional
    public void deleteFPImages(String finishProductId) throws IOException {
        FinishProduct fp = finishProductRepository.findById(finishProductId)
                .orElseThrow(() -> new AppException(ErrorCode.FINISH_PRODUCT_NOT_FOUND, "Không tìm thấy thành phẩm với id: " + finishProductId));
        if (StringUtils.hasText(fp.getImage())) {
            String publicId = cloudinaryService.extractPublicIdFromUrl(fp.getImage());
            if (publicId != null) {
                try {
                    cloudinaryService.deleteImage(publicId);
                } catch (Exception e) {
                    log.warn("Error deleting finish product image: {}", e.getMessage());
                }
            }
            fp.setImage(null);
            finishProductRepository.save(fp);
        }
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

    public FinishProduct findById(String finishProductId) {
        return finishProductRepository.findById(finishProductId)
                .orElseThrow(() -> new AppException(ErrorCode.FINISH_PRODUCT_NOT_FOUND));
    }

}
