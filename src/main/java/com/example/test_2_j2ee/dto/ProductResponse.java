package com.example.test_2_j2ee.dto;

import com.example.test_2_j2ee.model.Product;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * DTO để trả về thông tin sản phẩm trong REST API và Thymeleaf,
 * tránh LazyInitializationException và JSON circular reference.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductResponse {

    private UUID productId;
    private String productName;
    private String description;
    private Double price;
    private Integer stockQuantity;
    private String imageUrl;
    private Boolean isActive;
    private OffsetDateTime createdAt;

    // Thông tin category (flatten – không embed object)
    private UUID categoryId;
    private String categoryName;

    /**
     * Factory method: chuyển từ Product entity → ProductResponse DTO
     */
    public static ProductResponse from(Product product) {
        ProductResponse dto = ProductResponse.builder()
                .productId(product.getProductId())
                .productName(product.getProductName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stockQuantity(product.getStockQuantity())
                .imageUrl(product.getImageUrl())
                .isActive(product.getIsActive())
                .createdAt(product.getCreatedAt())
                .build();

        if (product.getCategory() != null) {
            dto.setCategoryId(product.getCategory().getCategoryId());
            dto.setCategoryName(product.getCategory().getCategoryName());
        }

        return dto;
    }
}