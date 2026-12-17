package com.stock_mate.BE.controller.v1;

import com.stock_mate.BE.dto.request.FinishProductRequest;
import com.stock_mate.BE.dto.request.FinishProductUpdateRequest;
import com.stock_mate.BE.dto.response.FinishProductResponse;
import com.stock_mate.BE.dto.response.ResponseObject;
import com.stock_mate.BE.enums.EntityStatus;
import com.stock_mate.BE.service.FinishProductService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@Tag(name = "Finish Product", description = "API Quản lý sản phẩm hoàn thiện")
@RestController
@RequestMapping("/v1/finish-products")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FinishProductV1Controller {
    @Autowired
    FinishProductService finishProductService;

    @PostMapping
    public ResponseObject<FinishProductResponse> createFinishProduct(@RequestBody FinishProductRequest request) {
        return ResponseObject.<FinishProductResponse>builder()
                .status(1000)
                .message("Tạo mới thành phẩm thành công")
                .data(finishProductService.createFinishProduct(request))
                .build();
    }

    @PutMapping
    public ResponseObject<FinishProductResponse> updateFinishProduct(@RequestBody FinishProductUpdateRequest updateRequest) {
        return ResponseObject.<FinishProductResponse>builder()
                .status(1000)
                .message("Cập nhật thành phẩm thành công")
                .data(finishProductService.updateFinishProduct(updateRequest))
                .build();
    }

    @DeleteMapping("/{finishProductId}")
    public ResponseObject<Boolean> deleteFinishProduct(@PathVariable String finishProductId) throws IOException {
        return ResponseObject.<Boolean>builder()
                .status(1000)
                .message("Xóa thành phẩm thành công")
                .data(finishProductService.deleteFinishProduct(finishProductId))
                .build();
    }

    @GetMapping("/{finishProductId}")
    public ResponseObject<FinishProductResponse> getFinishProductById(@PathVariable String finishProductId) {
        FinishProductResponse finishProduct = finishProductService.getFinishProductById(finishProductId);
        return ResponseObject.<FinishProductResponse>builder()
                .status(1000)
                .data(finishProduct)
                .message("Lấy thông tin thành phẩm thành công")
                .build();
    }

    // Lấy danh sách thành phẩm hoàn thiện
    @GetMapping()
    public ResponseObject<Page<FinishProductResponse>> getAllFinishProducts(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "ACTIVE") EntityStatus status,
            @RequestParam(defaultValue = "name,asc") String[] sort) {

        String combinedSearch;
        if (search == null || search.isEmpty()) {
            combinedSearch = status.name();
        } else {
            combinedSearch = status.name() + "," + search;
        }
        return ResponseObject.<Page<FinishProductResponse>>builder()
                .status(1000)
                .data(finishProductService.getAll(combinedSearch, page, size, sort))
                .message("Lấy danh sách thành phẩm thành công")
                .build();
    }

    // Cập nhật trạng thái thành phẩm (ACTIVE / INACTIVE)
    @PutMapping("/{finishProductId}/status")
    public ResponseObject<FinishProductResponse> updateStatus(
            @PathVariable String finishProductId,
            @RequestParam EntityStatus status) {
        return ResponseObject.<FinishProductResponse>builder()
                .status(1000)
                .data(finishProductService.updateStatus(finishProductId, status))
                .message(status == EntityStatus.INACTIVE ? "Vô hiệu thành phẩm thành công" : "Kích hoạt lại thành phẩm thành công")
                .build();
    }

    // Xóa ảnh của thành phẩm
    @DeleteMapping("/{finishProductId}/images")
    public ResponseObject<Boolean> deleteFinishProductImages(@PathVariable String finishProductId) throws IOException {
        finishProductService.deleteFPImages(finishProductId);
        return ResponseObject.<Boolean>builder()
                .status(1000)
                .message("Hình ảnh thuộc thành phẩm đã được xoá thành công")
                .build();
    }
}
