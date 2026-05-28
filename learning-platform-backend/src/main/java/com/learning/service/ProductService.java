package com.learning.service;

import com.learning.common.BusinessException;
import com.learning.entity.Product;
import com.learning.entity.User;
import com.learning.repository.ProductRepository;
import com.learning.repository.UserRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 商品服务（二手交易）
 * 负责商品的发布、浏览、搜索、上下架
 */
@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public ProductService(ProductRepository productRepository,
                          UserRepository userRepository) {
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    /** 发布商品 */
    public Product publishProduct(Product product, Long sellerId) {
        product.setSellerId(sellerId);
        product.setStatus("ON_SALE");
        product.setViewCount(0);
        return productRepository.save(product);
    }

    /** 编辑商品 */
    public Product updateProduct(Long id, Product product, Long sellerId) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException("商品不存在"));

        // 只能编辑自己的商品
        if (!existing.getSellerId().equals(sellerId)) {
            throw new BusinessException("无权编辑此商品");
        }

        existing.setTitle(product.getTitle());
        existing.setDescription(product.getDescription());
        existing.setPrice(product.getPrice());
        existing.setOriginalPrice(product.getOriginalPrice());
        existing.setCategory(product.getCategory());
        existing.setImages(product.getImages());
        existing.setContact(product.getContact());

        return productRepository.save(existing);
    }

    /** 下架商品 */
    public void offShelf(Long id, Long sellerId) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException("商品不存在"));

        if (!product.getSellerId().equals(sellerId)) {
            throw new BusinessException("无权操作此商品");
        }

        product.setStatus("OFF_SHELF");
        productRepository.save(product);
    }

    /** 上架商品 */
    public void onShelf(Long id, Long sellerId) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException("商品不存在"));

        if (!product.getSellerId().equals(sellerId)) {
            throw new BusinessException("无权操作此商品");
        }

        product.setStatus("ON_SALE");
        productRepository.save(product);
    }

    /** 删除商品 */
    public void deleteProduct(Long id, Long sellerId) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException("商品不存在"));

        if (!product.getSellerId().equals(sellerId)) {
            throw new BusinessException("无权删除此商品");
        }

        productRepository.deleteById(id);
    }

    /** 获取商品详情（同时增加浏览次数） */
    public Product getProductDetail(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException("商品不存在"));

        // 增加浏览次数
        product.setViewCount(product.getViewCount() + 1);
        productRepository.save(product);

        // 填充卖家昵称
        userRepository.findById(product.getSellerId()).ifPresent(user -> {
            product.setSellerName(user.getNickname());
        });

        return product;
    }

    /** 多条件筛选 + 搜索 + 分页浏览商品 */
    public Page<Product> queryProducts(String category, BigDecimal minPrice,
                                        BigDecimal maxPrice, String keyword,
                                        int page, int size) {
        Specification<Product> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // 只显示在售商品
            predicates.add(cb.equal(root.get("status"), "ON_SALE"));

            // 分类筛选
            if (category != null && !category.isEmpty()) {
                predicates.add(cb.equal(root.get("category"), category));
            }

            // 价格区间
            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
            }

            // 关键词搜索
            if (keyword != null && !keyword.isEmpty()) {
                Predicate titleLike = cb.like(root.get("title"), "%" + keyword + "%");
                Predicate descLike = cb.like(root.get("description"), "%" + keyword + "%");
                predicates.add(cb.or(titleLike, descLike));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Product> result = productRepository.findAll(spec,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));

        // 填充卖家昵称
        for (Product p : result.getContent()) {
            userRepository.findById(p.getSellerId()).ifPresent(user -> {
                p.setSellerName(user.getNickname());
            });
        }

        return result;
    }

    /** 查询我发布的商品 */
    public Page<Product> getMyProducts(Long sellerId, int page, int size) {
        Page<Product> result = productRepository.findBySellerIdOrderByCreatedAtDesc(
                sellerId, PageRequest.of(page, size));

        for (Product p : result.getContent()) {
            userRepository.findById(p.getSellerId()).ifPresent(user -> {
                p.setSellerName(user.getNickname());
            });
        }

        return result;
    }
}
