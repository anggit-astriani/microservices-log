package com.programming.anggit.order_service.service;

import com.programming.anggit.order_service.dto.OrderRequest;
import com.programming.anggit.order_service.dto.OrderResponse;
import com.programming.anggit.order_service.dto.ProductDTO;
import com.programming.anggit.order_service.entity.Order;
import com.programming.anggit.order_service.repository.OrderRepository;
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

    private final OrderRepository orderRepository;
    private final RestTemplate restTemplate;

    @Value("${product-service.url}")
    private String productServiceUrl;

    public OrderResponse createOrder(OrderRequest request) {
        String url = productServiceUrl + "/api/products/" + request.getProductId();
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
        restTemplate.put(reduceStockUrl, Map.of(
                "id", product.getId(),
                "quantity", request.getQuantity()
        ));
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
