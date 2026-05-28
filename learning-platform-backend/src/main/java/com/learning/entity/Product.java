package com.learning.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品实体（二手学习资料交易）
 */
@Entity
@Table(name = "product")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 商品标题 */
    @Column(nullable = false, length = 200)
    private String title;

    /** 商品描述 */
    @Column(columnDefinition = "TEXT")
    private String description;

    /** 售价 */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    /** 原价（可选） */
    @Column(name = "original_price", precision = 10, scale = 2)
    private BigDecimal originalPrice;

    /**
     * 分类：
     * TEXTBOOK-教材 / NOTES-笔记 / EXERCISE-习题 / OTHER-其他
     */
    @Column(nullable = false, length = 50)
    private String category;

    /** 图片URL列表（JSON数组，1~3张） */
    @Column(columnDefinition = "TEXT")
    private String images;

    /**
     * 商品状态：
     * ON_SALE-在售 / OFF_SHELF-下架 / SOLD-已售
     */
    @Column(nullable = false, length = 20)
    private String status = "ON_SALE";

    /** 联系方式（QQ/微信/手机号） */
    @Column(length = 100)
    private String contact;

    /** 卖家ID */
    @Column(name = "seller_id", nullable = false)
    private Long sellerId;

    /** 浏览次数 */
    @Column(name = "view_count", nullable = false)
    private Integer viewCount = 0;

    /** 发布时间 */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** 更新时间 */
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // ==================== 关联属性 ====================

    /** 卖家昵称（非持久化，查询时填充） */
    @Transient
    private String sellerName;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ==================== Getter/Setter ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public BigDecimal getOriginalPrice() { return originalPrice; }
    public void setOriginalPrice(BigDecimal originalPrice) { this.originalPrice = originalPrice; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getImages() { return images; }
    public void setImages(String images) { this.images = images; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
    public Long getSellerId() { return sellerId; }
    public void setSellerId(Long sellerId) { this.sellerId = sellerId; }
    public Integer getViewCount() { return viewCount; }
    public void setViewCount(Integer viewCount) { this.viewCount = viewCount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public String getSellerName() { return sellerName; }
    public void setSellerName(String sellerName) { this.sellerName = sellerName; }
}
