package com.yashshah.api.controller;

import com.yashshah.api.model.Product;
import com.yashshah.api.service.ProductService;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @Getter @Setter
    static class ProductRequest {
        @NotBlank           String     name;
        String                         description;
        @NotNull @DecimalMin("0.01") BigDecimal price;
        @NotNull @Min(0)    Integer    stock;
        String                         category;
    }

    // Public reads
    @GetMapping
    public ResponseEntity<Page<Product>> list(
            @RequestParam(defaultValue = "0")         int    page,
            @RequestParam(defaultValue = "20")        int    size,
            @RequestParam(defaultValue = "createdAt") String sortBy
    ) {
        return ResponseEntity.ok(productService.getAllProducts(page, size, sortBy));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> get(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getById(id));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<Product>> search(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(productService.search(keyword, page, size));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<Page<Product>> byCategory(
            @PathVariable String category,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(productService.getByCategory(category, page, size));
    }

    @GetMapping("/price-range")
    public ResponseEntity<List<Product>> byPriceRange(
            @RequestParam BigDecimal min,
            @RequestParam BigDecimal max
    ) {
        return ResponseEntity.ok(productService.getByPriceRange(min, max));
    }

    // Admin/Manager writes
    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Product> create(
            @RequestBody ProductRequest req,
            Authentication auth
    ) {
        Product p = productService.create(
                req.getName(), req.getDescription(), req.getPrice(),
                req.getStock(), req.getCategory(), auth.getName()
        );
        return ResponseEntity.status(201).body(p);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Product> update(
            @PathVariable Long id,
            @RequestBody ProductRequest req
    ) {
        Product p = productService.update(
                id, req.getName(), req.getDescription(),
                req.getPrice(), req.getStock(), req.getCategory()
        );
        return ResponseEntity.ok(p);
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/admin/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> stats() {
        return ResponseEntity.ok(productService.getStats());
    }

    @GetMapping("/admin/low-stock")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<List<Product>> lowStock(
            @RequestParam(defaultValue = "10") int threshold
    ) {
        return ResponseEntity.ok(productService.getLowStockProducts(threshold));
    }
}
