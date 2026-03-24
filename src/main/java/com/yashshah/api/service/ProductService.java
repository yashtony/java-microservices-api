package com.yashshah.api.service;

import com.yashshah.api.model.Product;
import com.yashshah.api.model.User;
import com.yashshah.api.repository.ProductRepository;
import com.yashshah.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final UserRepository    userRepository;

    public Page<Product> getAllProducts(int page, int size, String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).descending());
        return productRepository.findByActiveTrue(pageable);
    }

    public Page<Product> getByCategory(String category, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return productRepository.findByCategoryAndActiveTrue(category, pageable);
    }

    public Page<Product> search(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return productRepository.searchByKeyword(keyword, pageable);
    }

    public Product getById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found: " + id));
    }

    public List<Product> getByPriceRange(BigDecimal min, BigDecimal max) {
        return productRepository.findByPriceRange(min, max);
    }

    public List<Product> getLowStockProducts(int threshold) {
        return productRepository.findLowStockProducts(threshold);
    }

    @Transactional
    public Product create(String name, String description, BigDecimal price,
                          Integer stock, String category, String createdByUsername) {
        User creator = userRepository.findByUsername(createdByUsername)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        Product product = Product.builder()
                .name(name)
                .description(description)
                .price(price)
                .stock(stock)
                .category(category)
                .active(true)
                .createdBy(creator)
                .build();

        return productRepository.save(product);
    }

    @Transactional
    public Product update(Long id, String name, String description,
                          BigDecimal price, Integer stock, String category) {
        Product product = getById(id);
        if (name        != null) product.setName(name);
        if (description != null) product.setDescription(description);
        if (price       != null) product.setPrice(price);
        if (stock       != null) product.setStock(stock);
        if (category    != null) product.setCategory(category);
        return productRepository.save(product);
    }

    @Transactional
    public void delete(Long id) {
        Product product = getById(id);
        product.setActive(false);  // Soft delete
        productRepository.save(product);
    }

    public Map<String, Object> getStats() {
        long total    = productRepository.count();
        long lowStock = productRepository.findLowStockProducts(10).size();
        return Map.of(
                "totalProducts",    total,
                "lowStockProducts", lowStock,
                "lowStockThreshold", 10
        );
    }
}
