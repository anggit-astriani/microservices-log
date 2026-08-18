package com.programming.anggit.order_service.service;

import com.programming.anggit.order_service.dto.OrderRequest;
import com.programming.anggit.order_service.dto.OrderResponse;
import com.programming.anggit.order_service.dto.ProductDTO;
import com.programming.anggit.order_service.entity.Order;
import com.programming.anggit.order_service.repository.OrderRepository;
import com.programming.anggit.shared_log_lib.helper.LogHelper;
import com.programming.anggit.shared_log_lib.model.Protocol;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderService {

    private static final String CREATED_BY = "SYSTEM";

    private final OrderRepository orderRepository;
    private final RestTemplate restTemplate;
    private final LogHelper logHelper;

    @Value("${product-service.url}")
    private String productServiceUrl;

    public OrderResponse createOrder(OrderRequest request) {
        String url = productServiceUrl + "/api/products/" + request.getProductId();

        try {
            ProductDTO product = restTemplate.getForObject(url, ProductDTO.class);
            logHelper.success("fetchProduct", "INTEGRATION", url, null, product, CREATED_BY, Protocol.REST);
        } catch (Exception e) {
            logHelper.error("fetchProduct", "INTEGRATION", url, null, CREATED_BY, Protocol.REST, "ORD-INTG-01", e);
            throw new RuntimeException("Gagal mengambil data produk dari Product Service", e);
        }

        ProductDTO product = restTemplate.getForObject(url, ProductDTO.class);

        if (product == null) {
            throw new RuntimeException("Produk tidak ditemukan di Product Service");
        }

        if (product.getStock() < request.getQuantity()) {
            throw new RuntimeException("Stok produk '" + product.getName() + "' tidak mencukupi");
        }

        double totalPrice = product.getPrice() * request.getQuantity();

        Order order = Order.builder()
                .productId(product.getId())
                .productName(product.getName())
                .quantity(request.getQuantity())
                .totalPrice(totalPrice)
                .status("CREATED")
                .orderDate(LocalDateTime.now())
                .build();

        Order saved = orderRepository.save(order);

        String reduceStockUrl = productServiceUrl + "/api/products/reduce-stock";
        Map<String, Object> payload = Map.of("id", product.getId(), "quantity", request.getQuantity());

        try {
            restTemplate.put(reduceStockUrl, payload);
            logHelper.success("reduceProductStock", "INTEGRATION", url, payload, null, CREATED_BY, Protocol.REST);
        } catch (Exception e) {
            logHelper.error("reduceProductStock", "INTEGRATION", url, payload, CREATED_BY, Protocol.REST, "ORD-INTG-02", e);
            throw new RuntimeException("Gagal mengurangi stok produk di Product Service", e);
        }

        return toDto(saved);
    }

    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order dengan id \" + id + \" tidak ditemukan"));
        return toDto(order);
    }

    public OrderResponse toDto(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .productId(order.getProductId())
                .productName(order.getProductName())
                .quantity(order.getQuantity())
                .totalPrice(order.getTotalPrice())
                .status(order.getStatus())
                .orderDate(order.getOrderDate())
                .build();
    }
}
