package com.example.test_2_j2ee.controller;

import com.example.test_2_j2ee.dto.ProductResponse;
import com.example.test_2_j2ee.model.Product;
import com.example.test_2_j2ee.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("${api.prefix}/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    // GET /api/v1/products  ← Lấy tất cả (giữ nguyên cho compat)
    @GetMapping
    public List<ProductResponse> getAllProducts() {
        return productService.getAllProducts()
                .stream()
                .map(ProductResponse::from)
                .collect(Collectors.toList());
    }

    /**
     * GET /api/v1/products/search
     * Câu 1: keyword  → tìm theo tên
     * Câu 2: page, size → phân trang
     * Câu 3: sortBy=price&sortDir=asc|desc → sắp xếp
     * Câu 4: categoryId → lọc theo danh mục
     *
     * Ví dụ: /api/v1/products/search?keyword=áo&categoryId=xxx&sortBy=price&sortDir=asc&page=0&size=5
     */
    @GetMapping("/search")
    public ResponseEntity<Page<ProductResponse>> searchProducts(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        Page<Product> productPage = productService.searchProducts(
                keyword, categoryId, sortBy, sortDir, page, size);

        Page<ProductResponse> responsePage = productPage.map(ProductResponse::from);
        return ResponseEntity.ok(responsePage);
    }

    // GET /api/v1/products/{id}
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable UUID id) {
        Product product = productService.getProductById(id);
        return ResponseEntity.ok(ProductResponse.from(product));
    }

    // POST /api/v1/products  (ADMIN)
    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody Product product) {
        Product saved = productService.createProduct(product);
        return ResponseEntity.ok(ProductResponse.from(saved));
    }

    // PUT /api/v1/products/{id}  (ADMIN)
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable UUID id,
            @Valid @RequestBody Product productDetails) {
        Product updated = productService.updateProduct(id, productDetails);
        return ResponseEntity.ok(ProductResponse.from(updated));
    }

    // DELETE /api/v1/products/{id}  (ADMIN)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable UUID id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}