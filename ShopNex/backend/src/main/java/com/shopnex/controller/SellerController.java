package com.shopnex.controller;

import com.shopnex.dto.SellerStatsResponse;
import com.shopnex.model.OrderStatus;
import com.shopnex.model.ProductStatus;
import com.shopnex.service.SellerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/seller")
@CrossOrigin(origins = "*")
public class SellerController {

    @Autowired
    private SellerService sellerService;

    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboardStats(Authentication authentication) {
        try {
            System.out.println("=== SELLER DASHBOARD DEBUG ===");
            System.out.println("Request received for /api/seller/dashboard");
            System.out.println("Authentication: " + (authentication != null ? authentication.getName() : "null"));
            System.out.println("Authentication details: " + authentication);

            if (authentication == null || !authentication.isAuthenticated()) {
                System.out.println("Authentication failed - user not authenticated");
                return ResponseEntity.status(401).body("Authentication required");
            }

            String userEmail = authentication.getName();
            SellerStatsResponse stats = sellerService.getDashboardStats(userEmail);

            System.out.println("Returning stats: " + stats.getTotalProducts() + " products, " + stats.getTotalRevenue() + " revenue");
            return ResponseEntity.ok(stats);
        } catch (RuntimeException e) {
            if (e.getMessage() != null && e.getMessage().contains("Access denied")) {
                System.err.println("Access denied: " + e.getMessage());
                return ResponseEntity.status(403).body(e.getMessage());
            }
            System.err.println("Error getting dashboard stats: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body("Internal server error: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Error getting dashboard stats: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body("Internal server error: " + e.getMessage());
        }
    }

    @GetMapping("/products")
    public ResponseEntity<List<Map<String, Object>>> getSellerProducts(
            Authentication authentication,
            @RequestParam(required = false) ProductStatus status) {
        try {
            System.out.println("=== SELLER PRODUCTS DEBUG ===");
            System.out.println("Request received for /api/seller/products");
            System.out.println("Authentication: " + (authentication != null ? authentication.getName() : "null"));

            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401).build();
            }

            String userEmail = authentication.getName();
            List<Map<String, Object>> products = sellerService.getSellerProducts(userEmail, status);

            System.out.println("Returning " + products.size() + " products");
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            System.err.println("Error getting seller products: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @GetMapping("/orders")
    public ResponseEntity<List<Map<String, Object>>> getSellerOrders(
            Authentication authentication,
            @RequestParam(required = false) OrderStatus status) {
        try {
            System.out.println("=== /api/seller/orders endpoint hit ===");
            System.out.println("=== SELLER ORDERS DEBUG ===");
            System.out.println("Request received for /api/seller/orders");
            System.out.println("Authentication: " + (authentication != null ? authentication.getName() : "null"));

            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401).build();
            }

            String userEmail = authentication.getName();
            List<Map<String, Object>> orders = sellerService.getSellerOrders(userEmail, status);

            System.out.println("Returning " + orders.size() + " orders");
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            System.err.println("Error getting seller orders: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @PutMapping("/products/{productId}/status")
    public ResponseEntity<Map<String, Object>> updateProductStatus(
            Authentication authentication,
            @PathVariable Long productId,
            @RequestParam ProductStatus status) {
        try {
            System.out.println("=== UPDATE PRODUCT STATUS DEBUG ===");
            System.out.println("Request received for /api/seller/products/" + productId + "/status");
            System.out.println("New status: " + status);
            System.out.println("Authentication: " + (authentication != null ? authentication.getName() : "null"));

            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401).build();
            }

            String userEmail = authentication.getName();
            Map<String, Object> response = sellerService.updateProductStatus(userEmail, productId, status);

            System.out.println("Product status updated successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("Error updating product status: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @DeleteMapping("/products/{productId}")
    public ResponseEntity<String> deleteProduct(
            Authentication authentication,
            @PathVariable Long productId) {
        try {
            System.out.println("=== DELETE PRODUCT DEBUG ===");
            System.out.println("Request received for /api/seller/products/" + productId);
            System.out.println("Authentication: " + (authentication != null ? authentication.getName() : "null"));

            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401).build();
            }

            String userEmail = authentication.getName();
            sellerService.deleteProduct(userEmail, productId);

            System.out.println("Product deleted successfully");
            return ResponseEntity.ok("Product deleted successfully");
        } catch (Exception e) {
            System.err.println("Error deleting product: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @GetMapping("/analytics")
    public ResponseEntity<Map<String, Object>> getSalesAnalytics(Authentication authentication) {
        try {
            System.out.println("=== SALES ANALYTICS DEBUG ===");
            System.out.println("Request received for /api/seller/analytics");
            System.out.println("Authentication: " + (authentication != null ? authentication.getName() : "null"));

            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401).build();
            }

            String userEmail = authentication.getName();
            Map<String, Object> analytics = sellerService.getSalesAnalytics(userEmail);

            System.out.println("Returning analytics data");
            return ResponseEntity.ok(analytics);
        } catch (Exception e) {
            System.err.println("Error getting sales analytics: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    // You can keep your test endpoints if you want
    @GetMapping("/test")
    public ResponseEntity<String> testAuth(Authentication authentication) {
        try {
            System.out.println("=== SELLER TEST ENDPOINT DEBUG ===");
            System.out.println("Request received for /api/seller/test");
            System.out.println("Authentication: " + (authentication != null ? authentication.getName() : "null"));
            System.out.println("Authentication details: " + authentication);

            if (authentication != null && authentication.isAuthenticated()) {
                System.out.println("Authentication successful for user: " + authentication.getName());
                return ResponseEntity.ok("Authentication working! User: " + authentication.getName());
            } else {
                System.out.println("Authentication failed - user not authenticated");
                return ResponseEntity.status(401).body("Authentication failed");
            }
        } catch (Exception e) {
            System.err.println("Error in test endpoint: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body("Server error: " + e.getMessage());
        }
    }

    @GetMapping("/test-simple")
    public ResponseEntity<String> testSimple() {
        System.out.println("=== SELLER SIMPLE TEST ENDPOINT CALLED ===");
        return ResponseEntity.ok("Seller endpoint is working!");
    }
}