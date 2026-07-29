package com.example.productservice.service;

import com.example.productservice.dto.ProductRequestDTO;
import com.example.productservice.dto.ProductResponseDTO;
import com.example.productservice.entity.Product;
import com.example.productservice.exception.ResourceNotFoundException;
import com.example.productservice.mapper.ProductMapper;
import com.example.productservice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    // ✅ Cache with Redis
    @Cacheable(value = "products", key = "#id")
    public ProductResponseDTO getProductById(Long id) {
        log.info("🔄 Fetching product from DATABASE for id: {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));

        return productMapper.toResponseDTO(product);
    }

    public List<ProductResponseDTO> getAllProducts() {
        log.info("📋 Fetching all products from DATABASE");
        return productRepository.findAll()
                .stream()
                .map(productMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public ProductResponseDTO createProduct(ProductRequestDTO requestDTO) {
        log.info("🆕 Creating new product: {}", requestDTO.getName());

        Product product = productMapper.toEntity(requestDTO);
        Product savedProduct = productRepository.save(product);

        log.info("✅ Product created successfully with id: {}", savedProduct.getId());
        return productMapper.toResponseDTO(savedProduct);
    }

    // ✅ Evict cache when updating
    @CacheEvict(value = "products", key = "#id")
    @Transactional
    public ProductResponseDTO updateProduct(Long id, ProductRequestDTO requestDTO) {
        log.info("🗑️ Evicting cache for product id: {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));

        productMapper.updateEntity(product, requestDTO);
        Product updatedProduct = productRepository.save(product);

        log.info("✅ Product updated successfully: {}", id);
        return productMapper.toResponseDTO(updatedProduct);
    }

    // ✅ Evict cache when deleting
    @CacheEvict(value = "products", key = "#id")
    @Transactional
    public void deleteProduct(Long id) {
        log.info("🗑️ Evicting cache for deleted product id: {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));

        productRepository.delete(product);
        log.info("✅ Product deleted successfully: {}", id);
    }

    // ✅ Evict all cache
    @CacheEvict(value = "products", allEntries = true)
    public void clearAllCache() {
        log.info("🗑️ Clearing ALL product cache");
    }
}