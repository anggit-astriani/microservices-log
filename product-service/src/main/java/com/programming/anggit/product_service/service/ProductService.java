package com.programming.anggit.product_service.service;

import java.util.List;

import com.programming.anggit.shared_log_lib.helper.ServiceLogHelper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.programming.anggit.product_service.dto.ProductDTO;
import com.programming.anggit.product_service.entity.Product;
import com.programming.anggit.product_service.repository.ProductRepository;
import com.programming.anggit.shared_log_lib.constant.TransactionType;
import com.programming.anggit.shared_log_lib.helper.LogHelper;
import com.programming.anggit.shared_log_lib.model.LogParam;
import com.programming.anggit.shared_log_lib.model.Protocol;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final LogHelper logHelper;
    private final ServiceLogHelper serviceLogHelper;

//    public List<ProductDTO> getAllProducts() {
//        return productRepository.findAll()
//                .stream()
//                .map(this::toDTO)
//                .toList();
//    }
//
//    public ProductDTO getProductById(Long id) {
//        Product product = productRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Product dengan id " + id + " tidak ditemukan"));
//        return toDTO(product);
//    }
//
//    public ProductDTO createProduct(ProductDTO dto) {
//        Product product = Product.builder()
//                .name(dto.getName())
//                .price(dto.getPrice())
//                .stock(dto.getStock())
//                .build();
//
//        Product saved = productRepository.save(product);
//        return toDTO(saved);
//    }
//
//    public ProductDTO reduceStock(Long id, Integer qty) {
//        Product product = productRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Produk dengan id " + id + " tidak ditemukan"));
//
//        if (product.getStock() < qty) {
//            throw new RuntimeException("Stok produk '" + product.getName() + "' tidak mencukupi");
//        }
//
//        product.setStock(product.getStock() - qty);
//        Product updated = productRepository.save(product);
//        return toDTO(updated);
//    }
    public List<ProductDTO> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public ProductDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> serviceLogHelper.logAndThrowServiceException(
                HttpStatus.NOT_FOUND,
                "ProductService-getProductById",
                TransactionType.PRODUK,
                "Product dengan id " + id + " tidak ditemukan"));

//        product.setName(null);
//        System.out.println(product.getName().length());

        return toDTO(product);
    }

    public ProductDTO createProduct(ProductDTO dto) {
        Product product = Product.builder()
                .name(dto.getName())
                .price(dto.getPrice())
                .stock(dto.getStock())
                .build();

        Product saved = productRepository.save(product);
        return toDTO(saved);
    }

    public ProductDTO reduceStock(Long id, Integer qty) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> serviceLogHelper.logAndThrowServiceException(
                HttpStatus.NOT_FOUND,
                "ProductService-reduceStock",
                TransactionType.PRODUK,
                "Produk dengan id " + id + " tidak ditemukan"
        ));

        if (product.getStock() < qty) {
            throw serviceLogHelper.logAndThrowServiceException(
                    HttpStatus.BAD_REQUEST,
                    "ProductService-reduceStock",
                    TransactionType.PRODUK,
                    "Stok produk '" + product.getName() + "' tidak mencukupi"
            );
        }

        product.setStock(product.getStock() - qty);
        Product updated = productRepository.save(product);
        return toDTO(updated);
    }

    private ProductDTO toDTO(Product product) {
        return ProductDTO.builder()
                .id(product.getId())
                .name(product.getName())
                .price(product.getPrice())
                .stock(product.getStock())
                .build();
    }
}
