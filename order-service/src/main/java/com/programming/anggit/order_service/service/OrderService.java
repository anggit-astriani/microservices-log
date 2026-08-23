package com.programming.anggit.order_service.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import com.programming.anggit.shared_log_lib.constant.TransactionType;
import com.programming.anggit.shared_log_lib.helper.ServiceLogHelper;
import com.programming.anggit.shared_log_lib.model.LogParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.programming.anggit.order_service.dto.OrderRequest;
import com.programming.anggit.order_service.dto.OrderResponse;
import com.programming.anggit.order_service.dto.ProductDTO;
import com.programming.anggit.order_service.entity.Order;
import com.programming.anggit.order_service.repository.OrderRepository;
import com.programming.anggit.shared_log_lib.helper.LogHelper;
import com.programming.anggit.shared_log_lib.model.ApiResponse;
import com.programming.anggit.shared_log_lib.model.Protocol;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestTemplate restTemplate;
    private final LogHelper logHelper;
    private final ServiceLogHelper serviceLogHelper;

    @Value("${product-service.url}")
    private String productServiceUrl;

//    public OrderResponse createOrder(OrderRequest request) {
//        String productUrl = productServiceUrl + "/api/products/" + request.getProductId();
//        ProductDTO product = null;
//
//        try {
//            ResponseEntity<ApiResponse<ProductDTO>> responseEntity = restTemplate.exchange(
//                    productUrl,
//                    HttpMethod.GET,
//                    null,
//                    new ParameterizedTypeReference<ApiResponse<ProductDTO>>() {
//            }
//            );
//
//            ApiResponse<ProductDTO> apiResponse = responseEntity.getBody();
//            if (apiResponse != null && apiResponse.getData() != null) {
//                product = apiResponse.getData();
//            }
//
////            logHelper.success("OrderService-createOrder", "INTEGRATION", url, null, product, CREATED_BY, Protocol.REST);
//            logHelper.log(LogParam.builder()
//                    .tagService("OrderService-createOrder")
//                    .transactionType(TransactionType.ORDER_INTEGRATION)
//                    .httpUrl(productUrl)
//                    .request(null)
//                    .response(product)
//                    .protocol(Protocol.REST)
//                    .build());
//        } catch (Exception e) {
////            logHelper.error("OrderService-createOrder", "INTEGRATION", url, null, CREATED_BY, Protocol.REST, "ORD-INTG-01", e);
//            logHelper.log(LogParam.builder()
//                    .tagService("OrderService-createOrder")
//                    .transactionType(TransactionType.ORDER_INTEGRATION)
//                    .httpUrl(productUrl)
//                    .request(null)
//                    .protocol(Protocol.REST)
//                    .errorCode("ORD-INTG-01")
//                    .exception(e)
//                    .build());
//            throw new RuntimeException("Gagal mengambil data produk dari Product Service", e);
//        }
//
//        if (product == null || product.getStock() == null) {
//            throw new RuntimeException("Produk tidak ditemukan atau stok kosong di Product Service");
//        }
//
//        if (product.getStock() < request.getQuantity()) {
//            throw new RuntimeException("Stok produk '" + product.getName() + "' tidak mencukupi");
//        }
//
//        double totalPrice = product.getPrice() * request.getQuantity();
//
//        Order order = Order.builder()
//                .productId(product.getId())
//                .productName(product.getName())
//                .quantity(request.getQuantity())
//                .totalPrice(totalPrice)
//                .status("CREATED")
//                .orderDate(LocalDateTime.now())
//                .build();
//
//        Order saved = orderRepository.save(order);
//
//        String reduceStockUrl = productServiceUrl + "/api/products/reduce-stock";
//        Map<String, Object> payload = Map.of("id", product.getId(), "quantity", request.getQuantity());
//
//        try {
//            restTemplate.put(reduceStockUrl, payload);
////            logHelper.success("OrderService-createOrder", "INTEGRATION", reduceStockUrl, payload, null, CREATED_BY, Protocol.REST);
//            logHelper.log(LogParam.builder()
//                    .tagService("OrderService-createOrder")
//                    .transactionType(TransactionType.ORDER_INTEGRATION)
//                    .httpUrl(reduceStockUrl)
//                    .request(payload)
//                    .response(null)
//                    .protocol(Protocol.REST)
//                    .build());
//        } catch (Exception e) {
////            logHelper.error("OrderService-createOrder", "INTEGRATION", reduceStockUrl, payload, CREATED_BY, Protocol.REST, "ORD-INTG-02", e);
//            logHelper.log(LogParam.builder()
//                    .tagService("OrderService-createOrder")
//                    .transactionType(TransactionType.ORDER_INTEGRATION)
//                    .httpUrl(reduceStockUrl)
//                    .request(payload)
//                    .protocol(Protocol.REST)
//                    .errorCode("ORD-INTG-02")
//                    .exception(e)
//                    .build());
//            throw new RuntimeException("Gagal mengurangi stok produk di Product Service", e);
//        }
//
//        return toDto(saved);
//    }

    public OrderResponse createOrder(OrderRequest request) {
        ProductDTO product = fetchAndValidateProduct(request.getProductId(), request.getQuantity());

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

        reduceProductStock(product.getId(), request.getQuantity());

        return toDto(saved);
    }

    private ProductDTO fetchAndValidateProduct(Long productId, Integer quantity) {
        String productUrl = productServiceUrl + "/api/products/" + productId;
        ProductDTO product = null;

        try {
            ResponseEntity<ApiResponse<ProductDTO>> responseEntity = restTemplate.exchange(
                    productUrl,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<ApiResponse<ProductDTO>>() {}
            );

            ApiResponse<ProductDTO> apiResponse = responseEntity.getBody();
            if (apiResponse != null && apiResponse.getData() != null) {
                product = apiResponse.getData();
            }

        } catch (Exception e) {
//            logHelper.log(LogParam.builder()
//                    .tagService("OrderService-fetchAndValidateProduct")
//                    .transactionType(TransactionType.ORDER_INTEGRATION)
//                    .httpUrl(productUrl)
//                    .request(productId)
//                    .protocol(Protocol.REST)
//                    .errorCode("ORD-INTG-01")
//                    .exception(e)
//                    .build());
            throw serviceLogHelper.logAndThrowServiceException(HttpStatus.BAD_GATEWAY, "OrderService-fetchAndValidateProduct", TransactionType.ORDER,"Gagal mengambil data produk dari Product Service");
        }

        if (product == null || product.getStock() == null) {
            throw serviceLogHelper.logAndThrowServiceException(HttpStatus.NOT_FOUND, "OrderService-fetchAndValidateProduct", TransactionType.ORDER,"Produk tidak ditemukan atau stok kosong di Product Service");
        }

        if (product.getStock() < quantity) {
            throw serviceLogHelper.logAndThrowServiceException(HttpStatus.BAD_REQUEST, "OrderService-fetchAndValidateProduct", TransactionType.ORDER,"Stok produk '" + product.getName() + "' tidak mencukupi");
        }

        return product;
    }

    private void reduceProductStock(Long productId, Integer quantity) {
        String reduceStockUrl = productServiceUrl + "/api/products/reduce-stock";
        Map<String, Object> payload = Map.of("id", productId, "quantity", quantity);

        try {
            restTemplate.put(reduceStockUrl, payload);
        } catch (Exception e) {
//            logHelper.log(LogParam.builder()
//                    .tagService("OrderService-reduceStock")
//                    .transactionType(TransactionType.ORDER_INTEGRATION)
//                    .httpUrl(reduceStockUrl)
//                    .request(payload)
//                    .protocol(Protocol.REST)
//                    .errorCode("ORD-INTG-02")
//                    .exception(e)
//                    .build());
            throw serviceLogHelper.logAndThrowServiceException(HttpStatus.SERVICE_UNAVAILABLE,"OrderService.reduceProductStock", TransactionType.ORDER_INTEGRATION,"Gagal mengurangi stok produk di Product Service");
        }
    }

    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> serviceLogHelper.logAndThrowServiceException(HttpStatus.NOT_FOUND, "OrderService.getOrderById", TransactionType.ORDER,"Order dengan id " + id + " tidak ditemukan"));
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
