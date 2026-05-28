package com.learning.service;

import com.learning.common.BusinessException;
import com.learning.entity.OrderInfo;
import com.learning.entity.Product;
import com.learning.entity.User;
import com.learning.repository.OrderRepository;
import com.learning.repository.ProductRepository;
import com.learning.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 订单服务（二手交易，模拟支付）
 *
 * 状态流转：
 * PENDING(待付款) → PAID(已付款) → SHIPPED(待收货) → COMPLETED(已完成)
 * PENDING → CANCELLED(已取消，仅待付款状态可取消)
 */
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public OrderService(OrderRepository orderRepository,
                        ProductRepository productRepository,
                        UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    /**
     * 创建订单（点击购买）
     */
    @Transactional
    public OrderInfo createOrder(Long buyerId, Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException("商品不存在"));

        // 不能买自己的商品
        if (product.getSellerId().equals(buyerId)) {
            throw new BusinessException("不能购买自己的商品");
        }

        // 检查商品状态
        if (!"ON_SALE".equals(product.getStatus())) {
            throw new BusinessException("商品已下架或已售出");
        }

        // 创建订单
        OrderInfo order = new OrderInfo();
        order.setOrderNo(UUID.randomUUID().toString().replace("-", ""));
        order.setProductId(product.getId());
        order.setBuyerId(buyerId);
        order.setSellerId(product.getSellerId());
        order.setProductTitle(product.getTitle());
        // 取第一张图作为商品主图
        String images = product.getImages();
        if (images != null && !images.isEmpty()) {
            try {
                // 简单提取第一张图URL
                String cleaned = images.replace("[", "").replace("]", "").replace("\"", "");
                String[] parts = cleaned.split(",");
                if (parts.length > 0) {
                    order.setProductImage(parts[0].trim());
                }
            } catch (Exception ignored) {}
        }
        order.setPrice(product.getPrice());
        order.setContact(product.getContact());
        order.setStatus("PENDING");

        // 商品状态改为已售
        product.setStatus("SOLD");
        productRepository.save(product);

        OrderInfo saved = orderRepository.save(order);

        // 填充昵称
        fillNames(saved);

        return saved;
    }

    /**
     * 模拟支付（PENDING → PAID）
     */
    @Transactional
    public OrderInfo payOrder(Long orderId, Long userId) {
        OrderInfo order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("订单不存在"));

        if (!order.getBuyerId().equals(userId)) {
            throw new BusinessException("无权操作此订单");
        }
        if (!"PENDING".equals(order.getStatus())) {
            throw new BusinessException("当前订单状态不允许付款");
        }

        order.setStatus("PAID");
        order.setPaidAt(LocalDateTime.now());
        OrderInfo saved = orderRepository.save(order);
        fillNames(saved);
        return saved;
    }

    /**
     * 卖家发货（PAID → SHIPPED）
     */
    @Transactional
    public OrderInfo shipOrder(Long orderId, Long userId) {
        OrderInfo order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("订单不存在"));

        if (!order.getSellerId().equals(userId)) {
            throw new BusinessException("无权操作此订单");
        }
        if (!"PAID".equals(order.getStatus())) {
            throw new BusinessException("当前订单状态不允许发货");
        }

        order.setStatus("SHIPPED");
        OrderInfo saved = orderRepository.save(order);
        fillNames(saved);
        return saved;
    }

    /**
     * 确认收货（SHIPPED → COMPLETED）
     */
    @Transactional
    public OrderInfo completeOrder(Long orderId, Long userId) {
        OrderInfo order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("订单不存在"));

        if (!order.getBuyerId().equals(userId)) {
            throw new BusinessException("无权操作此订单");
        }
        if (!"SHIPPED".equals(order.getStatus())) {
            throw new BusinessException("当前订单状态不允许确认收货");
        }

        order.setStatus("COMPLETED");
        OrderInfo saved = orderRepository.save(order);
        fillNames(saved);
        return saved;
    }

    /**
     * 取消订单（PENDING → CANCELLED）
     */
    @Transactional
    public OrderInfo cancelOrder(Long orderId, Long userId) {
        OrderInfo order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("订单不存在"));

        if (!order.getBuyerId().equals(userId)) {
            throw new BusinessException("无权操作此订单");
        }
        if (!"PENDING".equals(order.getStatus())) {
            throw new BusinessException("只有待付款订单可以取消");
        }

        order.setStatus("CANCELLED");

        // 恢复商品为上架状态
        productRepository.findById(order.getProductId()).ifPresent(product -> {
            product.setStatus("ON_SALE");
            productRepository.save(product);
        });

        OrderInfo saved = orderRepository.save(order);
        fillNames(saved);
        return saved;
    }

    /** 根据ID获取订单 */
    public OrderInfo getOrderById(Long orderId) {
        OrderInfo order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("订单不存在"));
        fillNames(order);
        return order;
    }

    /** 我的购买订单 */
    public Page<OrderInfo> getMyBuyOrders(Long userId, int page, int size) {
        Page<OrderInfo> result = orderRepository.findByBuyerIdOrderByCreatedAtDesc(
                userId, PageRequest.of(page, size));
        for (OrderInfo o : result.getContent()) fillNames(o);
        return result;
    }

    /** 我的销售订单 */
    public Page<OrderInfo> getMySellOrders(Long userId, int page, int size) {
        Page<OrderInfo> result = orderRepository.findBySellerIdOrderByCreatedAtDesc(
                userId, PageRequest.of(page, size));
        for (OrderInfo o : result.getContent()) fillNames(o);
        return result;
    }

    /** 填充买卖双方昵称 */
    private void fillNames(OrderInfo order) {
        userRepository.findById(order.getBuyerId()).ifPresent(u -> order.setBuyerName(u.getNickname()));
        userRepository.findById(order.getSellerId()).ifPresent(u -> order.setSellerName(u.getNickname()));
    }
}
