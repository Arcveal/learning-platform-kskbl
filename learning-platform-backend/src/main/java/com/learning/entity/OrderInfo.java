package com.learning.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体（二手交易）
 */
@Entity
@Table(name = "order_info")
public class OrderInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 订单编号（UUID去横线，32位） */
    @Column(name = "order_no", nullable = false, unique = true, length = 32)
    private String orderNo;

    /** 商品ID */
    @Column(name = "product_id", nullable = false)
    private Long productId;

    /** 买家ID */
    @Column(name = "buyer_id", nullable = false)
    private Long buyerId;

    /** 卖家ID */
    @Column(name = "seller_id", nullable = false)
    private Long sellerId;

    /** 商品标题（冗余存储，防止后续商品被删除） */
    @Column(name = "product_title", nullable = false, length = 200)
    private String productTitle;

    /** 商品主图（冗余） */
    @Column(name = "product_image", length = 500)
    private String productImage;

    /** 成交价格 */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    /**
     * 订单状态（纯前端模拟支付，后端只管理状态流转）：
     * PENDING-待付款 / PAID-已付款 / SHIPPED-待收货 / COMPLETED-已完成 / CANCELLED-已取消
     */
    @Column(nullable = false, length = 20)
    private String status = "PENDING";

    /** 卖家联系方式 */
    @Column(length = 100)
    private String contact;

    /** 买家备注 */
    @Column(length = 500)
    private String remark;

    /** 付款时间 */
    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    /** 下单时间 */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** 更新时间 */
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // ==================== 关联属性 ====================

    /** 买家昵称（非持久化） */
    @Transient
    private String buyerName;

    /** 卖家昵称（非持久化） */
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
    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public Long getBuyerId() { return buyerId; }
    public void setBuyerId(Long buyerId) { this.buyerId = buyerId; }
    public Long getSellerId() { return sellerId; }
    public void setSellerId(Long sellerId) { this.sellerId = sellerId; }
    public String getProductTitle() { return productTitle; }
    public void setProductTitle(String productTitle) { this.productTitle = productTitle; }
    public String getProductImage() { return productImage; }
    public void setProductImage(String productImage) { this.productImage = productImage; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public LocalDateTime getPaidAt() { return paidAt; }
    public void setPaidAt(LocalDateTime paidAt) { this.paidAt = paidAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public String getBuyerName() { return buyerName; }
    public void setBuyerName(String buyerName) { this.buyerName = buyerName; }
    public String getSellerName() { return sellerName; }
    public void setSellerName(String sellerName) { this.sellerName = sellerName; }
}
