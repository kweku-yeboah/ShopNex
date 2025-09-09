package com.shopnex.controller;

import com.shopnex.model.Product;
import com.shopnex.model.ProductStatus;
import com.shopnex.model.User;
import com.shopnex.repository.ProductRepository;
import com.shopnex.repository.UserRepository;
import com.shopnex.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.math.BigDecimal;
import java.util.ArrayList;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;


    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        try {
            List<Product> products = productService.getAllProducts();
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        try {
            return productService.getProductById(id)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping
    public ResponseEntity<?> createProduct(@RequestBody Map<String, Object> productData,
                                           @RequestParam String userEmail) {
        try {
            if (userEmail == null) {
                return ResponseEntity.badRequest().body("User email is required");
            }

            User seller = userRepository.findByEmail(userEmail)
                    .orElseThrow(() -> new RuntimeException("User not found: " + userEmail));

            Product product = new Product();
            product.setName((String) productData.get("name"));
            product.setDescription((String) productData.get("description"));

            Object priceObj = productData.get("price");
            if (priceObj instanceof Number) {
                product.setPrice(BigDecimal.valueOf(((Number) priceObj).doubleValue()));
            } else {
                product.setPrice(new BigDecimal(priceObj.toString()));
            }

            product.setCategory((String) productData.get("category"));
            product.setStock((Integer) productData.get("stock"));
            product.setStatus(ProductStatus.ACTIVE);
            product.setCondition((String) productData.get("condition"));
            product.setFreeShipping((Boolean) productData.get("freeShipping"));

            Object shippingCostObj = productData.get("shippingCost");
            if (shippingCostObj != null) {
                if (shippingCostObj instanceof Number) {
                    product.setShippingCost(BigDecimal.valueOf(((Number) shippingCostObj).doubleValue()));
                } else {
                    product.setShippingCost(new BigDecimal(shippingCostObj.toString()));
                }
            } else {
                product.setShippingCost(BigDecimal.valueOf(0.0));
            }

            // Handle images from frontend (Cloudinary URLs)
            Object imagesObj = productData.get("images");
            if (imagesObj instanceof List<?>) {
                List<?> rawList = (List<?>) imagesObj;
                List<String> imageUrls = new ArrayList<>();
                for (Object o : rawList) {
                    if (o != null) imageUrls.add(o.toString());
                }
                product.setImages(imageUrls);
            }

            product.setSeller(seller);
            product.setRating(0.0);
            product.setReviews(0);

            Product createdProduct = productService.createProduct(product, seller.getId());

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Product created successfully");
            response.put("product", createdProduct);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to create product");
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @RequestBody Product product) {
        try {
            Product updatedProduct = productService.updateProduct(id, product);
            return ResponseEntity.ok(updatedProduct);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        try {
            productService.deleteProduct(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.notFound().build();
        }
    }

    // Only return ACTIVE products for seller (for MyProducts)
    @GetMapping("/seller/{sellerId}/active")
    public ResponseEntity<List<Product>> getActiveProductsBySeller(@PathVariable Long sellerId) {
        try {
            List<Product> products = productService.getActiveProductsBySeller(sellerId);
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    // Optionally, keep this for admin or analytics
    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<List<Product>> getProductsBySeller(@PathVariable Long sellerId) {
        try {
            List<Product> products = productService.getProductsBySeller(sellerId);
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @PutMapping("/{id}/restock")
    public ResponseEntity<?> restockProduct(
            @PathVariable Long id,
            @RequestParam int quantity
    ) {
        try {
            // Get current authenticated user
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String currentUserEmail = authentication.getName();

            // Find user
            User currentUser = userRepository.findByEmail(currentUserEmail)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Product updated = productService.restockProduct(id, quantity, currentUser);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Product restocked successfully");
            response.put("product", updated);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (SecurityException e) {
            return ResponseEntity.status(403).body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Failed to restock product");
        }
    }
    // Add this method to your existing ProductController.java
    @GetMapping("/{productId}/ratings/stats")
    public ResponseEntity<Map<String, Object>> getProductRatingStats(@PathVariable Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        Map<String, Object> stats = new HashMap<>();
        stats.put("averageRating", product.getRating() != null ? product.getRating() : 0.0);
        stats.put("totalReviews", product.getReviews() != null ? product.getReviews() : 0);

        return ResponseEntity.ok(stats);
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<Product>> getProductsByCategory(@PathVariable String category) {
        try {
            List<Product> products = productService.getProductsByCategory(category);
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
}