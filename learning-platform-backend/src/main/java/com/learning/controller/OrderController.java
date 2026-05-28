package com.learning.controller;

import com.learning.common.PageResult;
import com.learning.common.Result;
import com.learning.entity.OrderInfo;
import com.learning.service.OrderService;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

/**
 * 订单管理 Controller
 * 处理下单、支付、发货、收货、取消等
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /** 创建订单（点击购买） */
    @PostMapping
    public Result<OrderInfo> createOrder(@RequestParam Long productId) {
        Long userId = getCurrentUserId();
        OrderInfo order = orderService.createOrder(userId, productId);
        return Result.success("下单成功", order);
    }

    /** 模拟支付 */
    @PutMapping("/{id}/pay")
    public Result<OrderInfo> payOrder(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        return Result.success("支付成功", orderService.payOrder(id, userId));
    }

    /** 卖家发货 */
    @PutMapping("/{id}/ship")
    public Result<OrderInfo> shipOrder(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        return Result.success("发货成功", orderService.shipOrder(id, userId));
    }

    /** 买家确认收货 */
    @PutMapping("/{id}/complete")
    public Result<OrderInfo> completeOrder(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        return Result.success("确认收货成功", orderService.completeOrder(id, userId));
    }

    /** 取消订单 */
    @PutMapping("/{id}/cancel")
    public Result<OrderInfo> cancelOrder(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        return Result.success("订单已取消", orderService.cancelOrder(id, userId));
    }

    /** 查询订单详情 */
    @GetMapping("/{id}")
    public Result<OrderInfo> getOrder(@PathVariable Long id) {
        return Result.success(orderService.getOrderById(id));
    }

    /** 我的购买订单 */
    @GetMapping("/buy")
    public Result<PageResult<OrderInfo>> getBuyOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = getCurrentUserId();
        Page<OrderInfo> pageResult = orderService.getMyBuyOrders(userId, page, size);
        PageResult<OrderInfo> result = new PageResult<>(
                pageResult.getContent(), pageResult.getTotalElements(),
                pageResult.getNumber(), pageResult.getSize());
        return Result.success(result);
    }

    /** 我的销售订单 */
    @GetMapping("/sell")
    public Result<PageResult<OrderInfo>> getSellOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = getCurrentUserId();
        Page<OrderInfo> pageResult = orderService.getMySellOrders(userId, page, size);
        PageResult<OrderInfo> result = new PageResult<>(
                pageResult.getContent(), pageResult.getTotalElements(),
                pageResult.getNumber(), pageResult.getSize());
        return Result.success(result);
    }

    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (Long) auth.getPrincipal();
    }
}
