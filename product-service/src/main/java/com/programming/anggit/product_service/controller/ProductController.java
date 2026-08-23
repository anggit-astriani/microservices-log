package com.programming.anggit.product_service.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.programming.anggit.product_service.dto.ProductDTO;
import com.programming.anggit.product_service.service.ProductService;
import com.programming.anggit.shared_log_lib.helper.LogHelper;
import com.programming.anggit.shared_log_lib.model.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final LogHelper logHelper;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductDTO>>> getAllProducts() {
        try {
            List<ProductDTO> result = productService.getAllProducts();
            return ResponseEntity.ok(ApiResponse.success(result));
        } catch (Exception e) {
            // logHelper.log(LogParam.builder()
            //         .tagService("ProductController-getAllProducts")
            //         .transactionType(TransactionType.PRODUK)
            //         .request(null).protocol(Protocol.REST)
            //         .errorCode("500")
            //         .exception(e)
            //         .build());
            throw e;
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductDTO>> getProductById(@PathVariable Long id) {
        try {
            ProductDTO result = productService.getProductById(id);
            return ResponseEntity.ok(ApiResponse.success(result));
        } catch (Exception e) {
            // logHelper.log(LogParam.builder()
            //         .tagService("ProductController-getProductById")
            //         .transactionType(TransactionType.PRODUK)
            //         .request(null)
            //         .protocol(Protocol.REST)
            //         .errorCode("500")
            //         .exception(e)
            //         .build());
            throw e;
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProductDTO>> createProduct(@Valid @RequestBody ProductDTO dto) {
        try {
            ProductDTO created = productService.createProduct(dto);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success(HttpStatus.CREATED.value(), "Product created successfully", created));
        } catch (Exception e) {
            //     logHelper.log(LogParam.builder()
            //             .tagService("ProductController-createProduct")
            //             .transactionType(TransactionType.PRODUK)
            //             .request(dto)
            //             .protocol(Protocol.REST)
            //             .errorCode("500")
            //             .exception(e)
            //             .build());
            throw e;
        }
    }

    @PutMapping("reduce-stock")
    public ResponseEntity<ApiResponse<ProductDTO>> reduceStock(@RequestBody Map<String, Object> payload) {
        try {
            Long id = Long.parseLong(payload.get("id").toString());
            Integer qty = Integer.parseInt(payload.get("quantity").toString());
            ProductDTO result = productService.reduceStock(id, qty);
            return ResponseEntity.ok(ApiResponse.success(result));
        } catch (Exception e) {
            // logHelper.log(LogParam.builder()
            //         .tagService("ProductController-createProduct")
            //         .transactionType(TransactionType.PRODUK)
            //         .request(payload)
            //         .protocol(Protocol.REST)
            //         .errorCode("500")
            //         .exception(e)
            //         .build());
            throw e;
        }
    }
}
