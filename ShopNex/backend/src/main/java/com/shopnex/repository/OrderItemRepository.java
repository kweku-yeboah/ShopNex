package com.shopnex.repository;

import com.shopnex.model.OrderItem;
import com.shopnex.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    // Find order items by product
    List<OrderItem> findByProduct(Product product);

    // Find order items by order ID
    @Query("SELECT oi FROM OrderItem oi WHERE oi.order.id = :orderId")
    List<OrderItem> findByOrderId(@Param("orderId") Long orderId);

    // Find order items by product seller
    @Query("SELECT oi FROM OrderItem oi WHERE oi.product.seller.id = :sellerId")
    List<OrderItem> findByProductSellerId(@Param("sellerId") Long sellerId);

    // Count order items by product
    long countByProduct(Product product);

    // Count order items by product seller
    @Query("SELECT COUNT(oi) FROM OrderItem oi WHERE oi.product.seller.id = :sellerId")
    long countByProductSellerId(@Param("sellerId") Long sellerId);
}