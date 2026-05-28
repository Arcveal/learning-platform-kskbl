package com.learning.repository;

import com.learning.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    /** 查询在售商品（按发布时间倒序） */
    Page<Product> findByStatusOrderByCreatedAtDesc(String status, Pageable pageable);

    /** 按分类查询在售商品 */
    Page<Product> findByCategoryAndStatusOrderByCreatedAtDesc(String category, String status, Pageable pageable);

    /** 按卖家查询商品 */
    Page<Product> findBySellerIdOrderByCreatedAtDesc(Long sellerId, Pageable pageable);

    /** 关键词搜索（标题模糊匹配） */
    @Query("SELECT p FROM Product p WHERE p.status = :status AND p.title LIKE %:keyword% ORDER BY p.createdAt DESC")
    Page<Product> searchByKeyword(@Param("keyword") String keyword, @Param("status") String status, Pageable pageable);
}
