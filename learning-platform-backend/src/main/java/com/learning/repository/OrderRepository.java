package com.learning.repository;

import com.learning.entity.OrderInfo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<OrderInfo, Long> {

    /** 根据订单编号查询 */
    Optional<OrderInfo> findByOrderNo(String orderNo);

    /** 查询用户的购买订单 */
    Page<OrderInfo> findByBuyerIdOrderByCreatedAtDesc(Long buyerId, Pageable pageable);

    /** 查询用户的销售订单 */
    Page<OrderInfo> findBySellerIdOrderByCreatedAtDesc(Long sellerId, Pageable pageable);
}
