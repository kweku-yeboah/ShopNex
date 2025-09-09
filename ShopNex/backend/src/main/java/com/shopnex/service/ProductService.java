package com.shopnex.service;

import com.shopnex.model.Product;
import com.shopnex.model.ProductStatus;
import com.shopnex.model.User;
import com.shopnex.model.UserRole;
import com.shopnex.repository.ProductRepository;
import com.shopnex.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;

@Service
public class ProductService {
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    public List<Product> getAllProducts() {
        List<Product> products = productRepository.findByStatus(ProductStatus.ACTIVE);
        for (Product product : products) {
            product.setSeller(null);
        }
        return products;
    }

    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    public Product createProduct(Product product, Long sellerId) {
        User seller = userRepository.findById(sellerId)
                .orElseThrow(() -> new RuntimeException("Seller not found"));
        product.setSeller(seller);
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());

        if (product.getStatus() == null) {
            product.setStatus(ProductStatus.ACTIVE);
        }
        if (product.getStock() == null) {
            product.setStock(0);
        }
        if (product.getRating() == null) {
            product.setRating(0.0);
        }
        if (product.getReviews() == null) {
            product.setReviews(0);
        }
        if (product.getFreeShipping() == null) {
            product.setFreeShipping(false);
        }
        if (product.getShippingCost() == null) {
            product.setShippingCost(BigDecimal.valueOf(0.0));
        }

        return productRepository.save(product);
    }

    public Product updateProduct(Long id, Product updatedProduct) {
        return productRepository.findById(id)
                .map(product -> {
                    product.setName(updatedProduct.getName());
                    product.setDescription(updatedProduct.getDescription());
                    product.setPrice(updatedProduct.getPrice());
                    product.setImages(updatedProduct.getImages());
                    product.setCategory(updatedProduct.getCategory());
                    product.setStock(updatedProduct.getStock());
                    product.setCondition(updatedProduct.getCondition());
                    product.setFreeShipping(updatedProduct.getFreeShipping());
                    product.setShippingCost(updatedProduct.getShippingCost());
                    product.setStatus(updatedProduct.getStatus());
                    product.setUpdatedAt(LocalDateTime.now());
                    return productRepository.save(product);
                })
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    // SOFT DELETE: Set status to DELETED
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        product.setStatus(ProductStatus.DELETED);
        productRepository.save(product);
    }

    // Only return ACTIVE products for seller (for MyProducts)
    public List<Product> getActiveProductsBySeller(Long sellerId) {
        return productRepository.findBySellerIdAndStatus(sellerId, ProductStatus.ACTIVE);
    }

    // Optionally, keep this for admin or analytics
    public List<Product> getProductsBySeller(Long sellerId) {
        return productRepository.findBySellerId(sellerId);
    }

    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByCategory(category);
    }

    public Product restockProduct(Long productId, int quantityToAdd, User currentUser) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // Authorization: Only seller of this product or admin can restock
        boolean isSeller = product.getSeller() != null && product.getSeller().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == UserRole.ADMIN;

        if (!isSeller && !isAdmin) {
            throw new SecurityException("You are not authorized to restock this product.");
        }

        if (quantityToAdd <= 0) {
            throw new IllegalArgumentException("Restock quantity must be positive");
        }
        int newStock = (product.getStock() == null ? 0 : product.getStock()) + quantityToAdd;
        product.setStock(newStock);
        product.setUpdatedAt(java.time.LocalDateTime.now());
        return productRepository.save(product);
    }
}