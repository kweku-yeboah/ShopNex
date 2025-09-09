package com.shopnex.repository;

import com.shopnex.model.Order;
import com.shopnex.model.OrderStatus;
import com.shopnex.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
    List<Order> findByCustomerIdOrderByOrderDateDesc(Long customerId);
    List<Order> findByCustomer(User customer);
    List<Order> findByCustomerAndStatus(User customer, OrderStatus status);
    List<Order> findByStatus(OrderStatus status);
    List<Order> findByOrderDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    List<Order> findByCustomerAndOrderDateBetween(User customer, LocalDateTime startDate, LocalDateTime endDate);


@Query("SELECT DISTINCT o FROM Order o JOIN o.orderItems oi JOIN oi.product p WHERE p.seller = :seller")
List<Order> findOrdersBySeller(@Param("seller") User seller);

@Query("SELECT DISTINCT o FROM Order o JOIN o.orderItems oi JOIN oi.product p WHERE p.seller.id = :sellerId")
List<Order> findOrdersBySellerId(@Param("sellerId") Long sellerId);

@Query("SELECT DISTINCT o FROM Order o JOIN o.orderItems oi JOIN oi.product p WHERE p.seller = :seller AND o.status = :status")
List<Order> findOrdersBySellerAndStatus(@Param("seller") User seller, @Param("status") OrderStatus status);

@Query("SELECT DISTINCT o FROM Order o JOIN o.orderItems oi JOIN oi.product p WHERE p.seller.id = :sellerId AND o.status = :status")
List<Order> findOrdersBySellerIdAndStatus(@Param("sellerId") Long sellerId, @Param("status") OrderStatus status);

    @Query("SELECT DISTINCT o FROM Order o JOIN o.orderItems i WHERE i.product.seller.id = :sellerId")
    List<Order> findOrdersWithSellerItems(@Param("sellerId") Long sellerId);

    @Query("SELECT DISTINCT o FROM Order o JOIN o.orderItems i WHERE i.product.seller.id = :sellerId AND o.status = :status")
    List<Order> findOrdersWithSellerItemsAndStatus(@Param("sellerId") Long sellerId, @Param("status") OrderStatus status);

    long countByCustomerAndStatus(User customer, OrderStatus status);
    long countByStatus(OrderStatus status);

    @Query("SELECT COUNT(DISTINCT o) FROM Order o JOIN o.orderItems oi JOIN oi.product p WHERE p.seller = :seller")
    long countOrdersBySeller(@Param("seller") User seller);

    @Query("SELECT COUNT(DISTINCT o) FROM Order o JOIN o.orderItems oi JOIN oi.product p WHERE p.seller = :seller AND o.status = :status")
    long countOrdersBySellerAndStatus(@Param("seller") User seller, @Param("status") OrderStatus status);

    @Query("SELECT DISTINCT o FROM Order o JOIN o.orderItems oi JOIN oi.product p WHERE p.seller = :seller AND o.orderDate >= :startDate ORDER BY o.orderDate DESC")
    List<Order> findRecentOrdersBySeller(@Param("seller") User seller, @Param("startDate") LocalDateTime startDate);

    boolean existsByOrderNumber(String orderNumber);
    Optional<Order> findByOrderNumber(String orderNumber);

    @Query("SELECT o FROM Order o WHERE o.customer.email = :customerEmail ORDER BY o.createdAt DESC")
    List<Order> findByCustomerEmail(@Param("customerEmail") String customerEmail);

    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.customer.id = :customerId AND o.status = 'COMPLETED'")
    BigDecimal getTotalRevenueByCustomer(@Param("customerId") Long customerId);

    @Query("SELECT SUM(oi.price * oi.quantity) FROM Order o JOIN o.orderItems oi JOIN oi.product p WHERE p.seller.id = :sellerId AND o.status = 'COMPLETED'")
    BigDecimal getTotalRevenueBySeller(@Param("sellerId") Long sellerId);
}