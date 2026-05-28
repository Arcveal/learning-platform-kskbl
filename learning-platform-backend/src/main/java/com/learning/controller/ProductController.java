package com.learning.controller;

import com.learning.common.PageResult;
import com.learning.common.Result;
import com.learning.entity.Product;
import com.learning.service.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * 二手交易商品 Controller
 * 处理商品的发布、浏览、上下架
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /** 发布商品 */
    @PostMapping
    public Result<Product> publishProduct(@RequestBody Product product) {
        Long userId = getCurrentUserId();
        return Result.success("发布成功", productService.publishProduct(product, userId));
    }

    /** 编辑商品 */
    @PutMapping("/{id}")
    public Result<Product> updateProduct(@PathVariable Long id, @RequestBody Product product) {
        Long userId = getCurrentUserId();
        return Result.success("编辑成功", productService.updateProduct(id, product, userId));
    }

    /** 删除商品 */
    @DeleteMapping("/{id}")
    public Result<?> deleteProduct(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        productService.deleteProduct(id, userId);
        return Result.success("删除成功");
    }

    /** 下架商品 */
    @PutMapping("/{id}/off-shelf")
    public Result<?> offShelf(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        productService.offShelf(id, userId);
        return Result.success("已下架");
    }

    /** 上架商品 */
    @PutMapping("/{id}/on-shelf")
    public Result<?> onShelf(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        productService.onShelf(id, userId);
        return Result.success("已上架");
    }

    /** 获取商品详情 */
    @GetMapping("/{id}")
    public Result<Product> getProductDetail(@PathVariable Long id) {
        return Result.success(productService.getProductDetail(id));
    }

    /** 多条件筛选 + 搜索 + 分页 */
    @GetMapping
    public Result<PageResult<Product>> queryProducts(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {

        Page<Product> pageResult = productService.queryProducts(
                category, minPrice, maxPrice, keyword, page, size);

        PageResult<Product> result = new PageResult<>(
                pageResult.getContent(), pageResult.getTotalElements(),
                pageResult.getNumber(), pageResult.getSize());
        return Result.success(result);
    }

    /** 我发布的商品 */
    @GetMapping("/my")
    public Result<PageResult<Product>> getMyProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = getCurrentUserId();
        Page<Product> pageResult = productService.getMyProducts(userId, page, size);
        PageResult<Product> result = new PageResult<>(
                pageResult.getContent(), pageResult.getTotalElements(),
                pageResult.getNumber(), pageResult.getSize());
        return Result.success(result);
    }

    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (Long) auth.getPrincipal();
    }
}
