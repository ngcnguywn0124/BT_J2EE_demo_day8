package com.example.test_2_j2ee.service;

import com.example.test_2_j2ee.model.Product;
import com.example.test_2_j2ee.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    // =============================================
    // CRUD cơ bản
    // =============================================

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
    }

    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    public Product updateProduct(UUID id, Product productDetails) {
        Product product = getProductById(id);
        product.setProductName(productDetails.getProductName());
        product.setDescription(productDetails.getDescription());
        product.setPrice(productDetails.getPrice());
        product.setStockQuantity(productDetails.getStockQuantity());
        product.setImageUrl(productDetails.getImageUrl());
        product.setIsActive(productDetails.getIsActive());
        product.setCategory(productDetails.getCategory());
        return productRepository.save(product);
    }

    public void deleteProduct(UUID id) {
        Product product = getProductById(id);
        productRepository.delete(product);
    }

    // =============================================
    // Câu 1, 2, 3, 4: Search + Pagination + Sort + Filter
    // =============================================

    public Page<Product> searchProducts(String keyword, UUID categoryId,
                                        String sortBy, String sortDir,
                                        int page, int size) {

        // FIX: Khi dùng nativeQuery, Sort phải dùng tên cột DB thực tế (snake_case)
        // KHÔNG dùng "createdAt" → lỗi "column createdAt does not exist"
        // PHẢI dùng "created_at", "price", "product_name", v.v.
        String dbColumn;
        if ("price".equalsIgnoreCase(sortBy)) {
            dbColumn = "price";
        } else {
            dbColumn = "created_at";   // ← tên cột thực trong bảng products
        }

        Sort sort = "asc".equalsIgnoreCase(sortDir)
                ? Sort.by(dbColumn).ascending()
                : Sort.by(dbColumn).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        // Đổi chuỗi rỗng → null để "IS NULL" trong SQL hoạt động đúng
        String kw = (keyword != null && !keyword.isBlank()) ? keyword.trim() : null;

        return productRepository.searchProducts(kw, categoryId, pageable);
    }
}