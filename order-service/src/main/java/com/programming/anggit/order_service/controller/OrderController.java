package com.programming.anggit.order_service.controller;

import com.programming.anggit.order_service.dto.OrderRequest;
import com.programming.anggit.order_service.dto.OrderResponse;
import com.programming.anggit.order_service.service.OrderService;
import com.programming.anggit.shared_log_lib.constant.TransactionType;
import com.programming.anggit.shared_log_lib.helper.LogHelper;
import com.programming.anggit.shared_log_lib.model.ApiResponse;
import com.programming.anggit.shared_log_lib.model.LogParam;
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

    private final OrderService orderService;
    private final LogHelper logHelper;

    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(@Valid @RequestBody OrderRequest request) {
        try {
            OrderResponse created = orderService.createOrder(request);
            logHelper.log(LogParam.builder()
                    .tagService("OrderController-createOrder")
                    .transactionType(TransactionType.ORDER)
                    .request(request)
                    .response(created)
                    .protocol(Protocol.REST)
                    .build());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success(HttpStatus.CREATED.value(), "Order created successfully", created));
        } catch (Exception e) {
            throw e;
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getAllOrders() {
        try {
            List<OrderResponse> result = orderService.getAllOrders();
            return ResponseEntity.ok(ApiResponse.success(result));
        } catch (Exception e) {
            throw e;
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(@PathVariable Long id) {
        try {
            OrderResponse result = orderService.getOrderById(id);
            return ResponseEntity.ok(ApiResponse.success(result));
        } catch (Exception e) {
            throw e;
        }
    }
}
