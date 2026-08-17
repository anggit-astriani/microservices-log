package com.programming.anggit.product_service.service;

import com.programming.anggit.product_service.dto.ProductDTO;
import com.programming.anggit.product_service.entity.Product;
import com.programming.anggit.product_service.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public List<ProductDTO> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public ProductDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product dengan id " + id + "tidak ditemukan"));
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
                .orElseThrow(() -> new RuntimeException("Produk dengan id " + id + " tidak ditemukan"));

        if (product.getStock() < qty) {
            throw new RuntimeException("Stok produk '" + product.getName() + "' tidak mencukupi");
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
