package com.stock_mate.BE.controller.v1;

import com.stock_mate.BE.dto.request.RawMaterialRequest;
import com.stock_mate.BE.dto.request.RawMaterialUpdateRequest;
import com.stock_mate.BE.dto.response.RawMaterialResponse;
import com.stock_mate.BE.dto.response.ResponseObject;
import com.stock_mate.BE.service.RawMaterialService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Raw Material", description = "API Vật tư, Nguyên vật liệu")
@RestController
@RequestMapping("/v1/raw-materials")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RawMaterialV1Controller {
    @Autowired
    RawMaterialService rawMaterialService;

    @PostMapping
    public ResponseObject<RawMaterialResponse> createRawMaterial(@RequestBody RawMaterialRequest rawMaterialRequest) {
        return ResponseObject.<RawMaterialResponse>builder()
                .status(1000)
                .message("Tạo vật tư mới thành công")
                .data(rawMaterialService.createRawMaterial(rawMaterialRequest))
                .build();
    }

    @PutMapping
    public ResponseObject<RawMaterialResponse> updateRawMaterial(@RequestBody RawMaterialUpdateRequest uReq) {
        return ResponseObject.<RawMaterialResponse>builder()
                .status(1000)
                .message("Cập nhật vật tư thành công")
                .data(rawMaterialService.updateRawMaterial(uReq))
                .build();
    }

    //Lây danh sách vật tư
    @GetMapping()
    public ResponseObject<Page<RawMaterialResponse>> getAllRawMaterials(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "name,asc") String[] sort) {

        Page<RawMaterialResponse> list = rawMaterialService.getAll(search, page, size, sort);

        return ResponseObject.<Page<RawMaterialResponse>>builder()
                .status(1000)
                .data(list)
                .message("Lấy danh sách vật tư thành công")
                .build();
    }

    @GetMapping("/{materialId}")
    public ResponseObject<RawMaterialResponse> getRawMaterial(@PathVariable String materialId) {
        return ResponseObject.<RawMaterialResponse>builder()
                .status(1000)
                .message("Lấy vật tư thành công")
                .data(rawMaterialService.findById(materialId))
                .build();
    }

    @DeleteMapping("/{materialId}")
    public ResponseObject<Boolean> deleteAllRawMaterialImages(@PathVariable String materialId) {
        return ResponseObject.<Boolean>builder()
                .status(1000)
                .message("Xóa vật tư thành công")
                .data(rawMaterialService.deleteRawMaterial(materialId))
                .build();
    }

}
