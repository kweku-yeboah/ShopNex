package com.shopnex.repository;

import com.shopnex.model.Product;
import com.shopnex.model.ProductStatus;
import com.shopnex.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Find products by seller
    List<Product> findBySeller(User seller);

    // Find products by seller ID
    @Query("SELECT p FROM Product p WHERE p.seller.id = :sellerId")
    List<Product> findBySellerId(@Param("sellerId") Long sellerId);

    // Find products by seller and status
    List<Product> findBySellerAndStatus(User seller, ProductStatus status);

    // Find products by seller ID and status
    @Query("SELECT p FROM Product p WHERE p.seller.id = :sellerId AND p.status = :status")
    List<Product> findBySellerIdAndStatus(@Param("sellerId") Long sellerId, @Param("status") ProductStatus status);

    // Find products by status
    List<Product> findByStatus(ProductStatus status);

    // Find products by category
    List<Product> findByCategory(String category);

    // Find products by seller and category
    List<Product> findBySellerAndCategory(User seller, String category);

    // Find active products by seller
    @Query("SELECT p FROM Product p WHERE p.seller = :seller AND p.status = 'ACTIVE'")
    List<Product> findActiveProductsBySeller(@Param("seller") User seller);

    // Count products by seller and status
    long countBySellerAndStatus(User seller, ProductStatus status);

    // Count total products by seller
    long countBySeller(User seller);

    // Find products with low stock (less than 10)
    @Query("SELECT p FROM Product p WHERE p.seller = :seller AND p.stock < 10")
    List<Product> findLowStockProductsBySeller(@Param("seller") User seller);
}