package com.example.test_2_j2ee.repository;

import com.example.test_2_j2ee.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<Product, UUID> {

    /**
     * Native SQL query cho PostgreSQL.
     *
     * LƯU Ý QUAN TRỌNG về Sort khi dùng nativeQuery:
     * - KHÔNG thể dùng Sort.by("createdAt") vì native SQL cần tên cột DB thực tế.
     * - Sort phải được truyền qua Pageable với tên cột DB: "created_at", "price", v.v.
     * - Xem ProductService.buildPageable() để biết cách build đúng.
     */
    @Query(
        value = "SELECT * FROM products p " +
                "WHERE (:keyword IS NULL OR LOWER(CAST(p.product_name AS TEXT)) " +
                "         LIKE LOWER(CONCAT('%', CAST(:keyword AS TEXT), '%'))) " +
                "AND   (:categoryId IS NULL OR p.category_id = CAST(:categoryId AS uuid))",
        countQuery =
                "SELECT COUNT(*) FROM products p " +
                "WHERE (:keyword IS NULL OR LOWER(CAST(p.product_name AS TEXT)) " +
                "         LIKE LOWER(CONCAT('%', CAST(:keyword AS TEXT), '%'))) " +
                "AND   (:categoryId IS NULL OR p.category_id = CAST(:categoryId AS uuid))",
        nativeQuery = true
    )
    Page<Product> searchProducts(
            @Param("keyword")    String keyword,
            @Param("categoryId") UUID   categoryId,
            Pageable pageable);
}