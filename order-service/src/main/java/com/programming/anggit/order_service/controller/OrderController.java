package com.programming.anggit.order_service.controller;

import com.programming.anggit.order_service.dto.OrderRequest;
import com.programming.anggit.order_service.dto.OrderResponse;
import com.programming.anggit.order_service.service.OrderService;
import com.programming.anggit.shared_log_lib.helper.LogHelper;
import com.programming.anggit.shared_log_lib.model.Protocol;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private static final String CREATED_BY = "SYSTEM";

    private final OrderService orderService;
    private final LogHelper logHelper;

//    @PostMapping
//    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderRequest request) {
//        OrderResponse created = orderService.createOrder(request);
//        return ResponseEntity.status(HttpStatus.CREATED).body(created);
//    }
//
//    @GetMapping
//    public ResponseEntity<List<OrderResponse>> getAllOrders() {
//        return ResponseEntity.ok(orderService.getAllOrders());
//    }
//
//    @GetMapping("/{id}")
//    public ResponseEntity<OrderResponse> getOrderById(@PathVariable Long id) {
//        return ResponseEntity.ok(orderService.getOrderById(id));
//    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderRequest request) {
        String url = "/api/order";
        try {
            OrderResponse created = orderService.createOrder(request);
            logHelper.success("createOrder", "CREATE", url, request, created, CREATED_BY, Protocol.REST);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (Exception e) {
            logHelper.error("createOrder", "CREATE", url, request, CREATED_BY, Protocol.REST, "ORD-001", e);
            throw e;
        }
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getAllOrders() {
        String url = "/api/order";
        try {
            List<OrderResponse> result = orderService.getAllOrders();
            logHelper.success("getAllOrders", "QUERY", url, null, result, CREATED_BY, Protocol.REST);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            logHelper.error("getAllOrders", "QUERY", url, null, CREATED_BY, Protocol.REST, "ORD-002", e);
            throw e;
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable Long id) {
        String url = "/api/order/" + id;
        try {
            OrderResponse result = orderService.getOrderById(id);
            logHelper.success("getOrderById", "QUERY", url, null, result, CREATED_BY, Protocol.REST);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            logHelper.error("getOrderById", "QUERY", url, null, CREATED_BY, Protocol.REST, "ORD-003", e);
            throw e;
        }
    }
}
