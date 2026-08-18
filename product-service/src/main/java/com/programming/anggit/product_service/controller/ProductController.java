package com.programming.anggit.product_service.controller;

import com.programming.anggit.product_service.dto.ProductDTO;
import com.programming.anggit.product_service.service.ProductService;
import com.programming.anggit.shared_log_lib.helper.LogHelper;
import com.programming.anggit.shared_log_lib.model.Protocol;
import jakarta.validation.Valid;
import jakarta.websocket.server.PathParam;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    private static final String CREATED_BY = "SYSTEM";

    private final LogHelper logHelper;

//    @GetMapping
//    public ResponseEntity<List<ProductDTO>> getAllProducts() {
//        return ResponseEntity.ok(productService.getAllProducts());
//    }
//
//    @GetMapping("/{id}")
//    public ResponseEntity<ProductDTO> getProductById(@PathVariable Long id) {
//        return ResponseEntity.ok(productService.getProductById(id));
//    }
//
//    @PostMapping
//    public ResponseEntity<ProductDTO> createProduct(@Valid @RequestBody ProductDTO dto) {
//        ProductDTO created = productService.createProduct(dto);
//        return ResponseEntity.status(HttpStatus.CREATED).body(created);
//    }
//
//    @PutMapping("reduce-stock")
//    public ResponseEntity<ProductDTO> reduceStock(@RequestBody Map<String, Object> payload) {
//        Long id = Long.parseLong(payload.get("id").toString());
//        Integer qty = Integer.parseInt(payload.get("quantity").toString());
//        return ResponseEntity.ok(productService.reduceStock(id, qty));
//    }

    @GetMapping
    public ResponseEntity<List<ProductDTO>> getAllProducts() {
        String url = "/api/products";
        try {
            List<ProductDTO> result = productService.getAllProducts();
            logHelper.success("getAllProducts", "QUERY", url, null, result, CREATED_BY, Protocol.REST);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            logHelper.error("getAllProducts", "QUERY", url, null, CREATED_BY, Protocol.REST, "PRD-001", e);
            throw e;
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getProductById(@PathVariable Long id) {
        String url = "/api/products/" + id;
        try {
            ProductDTO result = productService.getProductById(id);
            logHelper.success("getProductById", "QUERY", url, null, result, CREATED_BY, Protocol.REST);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            logHelper.error("getProductById", "QUERY", url, null, CREATED_BY, Protocol.REST, "PRD-002", e);
            throw e;
        }
    }

    @PostMapping
    public ResponseEntity<ProductDTO> createProduct(@Valid @RequestBody ProductDTO dto) {
        String url = "/api/products";
        try {
            ProductDTO created = productService.createProduct(dto);
            logHelper.success("createProduct", "CREATE", url, dto, created, CREATED_BY, Protocol.REST);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (Exception e) {
            logHelper.error("createProduct", "CREATE", url, dto, CREATED_BY, Protocol.REST, "PRD-003", e);
            throw e;
        }
    }

    @PutMapping("reduce-stock")
    public ResponseEntity<ProductDTO> reduceStock(@RequestBody Map<String, Object> payload) {
        String url = "/api/products/reduce-stock";
        try {
            Long id = Long.parseLong(payload.get("id").toString());
            Integer qty = Integer.parseInt(payload.get("quantity").toString());
            ProductDTO result = productService.reduceStock(id, qty);
            logHelper.success("reduceStock", "UPDATE", url, payload, result, CREATED_BY, Protocol.REST);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            logHelper.error("reduceStock", "UPDATE", url, payload, CREATED_BY, Protocol.REST, "PRD-004", e);
            throw e;
        }
    }


}
