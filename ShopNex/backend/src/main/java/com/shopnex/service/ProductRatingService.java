package com.shopnex.service;

import com.shopnex.model.Product;
import com.shopnex.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductRatingService {

    @Autowired
    private ProductRepository productRepository;

    // Update product rating when a new rating is submitted
    @Transactional
    public void updateProductRating(Long productId, Integer newRating) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // Get current values
        Double currentRating = product.getRating() != null ? product.getRating() : 0.0;
        Integer currentReviews = product.getReviews() != null ? product.getReviews() : 0;

        // Calculate new average rating
        Double newAverageRating;
        if (currentReviews == 0) {
            newAverageRating = newRating.doubleValue();
        } else {
            Double totalRating = currentRating * currentReviews;
            newAverageRating = (totalRating + newRating) / (currentReviews + 1);
        }

        // Update product
        product.setRating(newAverageRating);
        product.setReviews(currentReviews + 1);

        productRepository.save(product);
    }

    // Update product rating when an existing rating is updated
    @Transactional
    public void updateExistingRating(Long productId, Integer oldRating, Integer newRating) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        Double currentRating = product.getRating() != null ? product.getRating() : 0.0;
        Integer currentReviews = product.getReviews() != null ? product.getReviews() : 0;

        // Recalculate average rating
        Double totalRating = currentRating * currentReviews;
        Double newTotalRating = totalRating - oldRating + newRating;
        Double newAverageRating = newTotalRating / currentReviews;

        product.setRating(newAverageRating);
        productRepository.save(product);
    }

    // Remove a rating from product calculation
    @Transactional
    public void removeRating(Long productId, Integer ratingToRemove) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        Double currentRating = product.getRating() != null ? product.getRating() : 0.0;
        Integer currentReviews = product.getReviews() != null ? product.getReviews() : 0;

        if (currentReviews > 1) {
            // Recalculate average rating
            Double totalRating = currentRating * currentReviews;
            Double newTotalRating = totalRating - ratingToRemove;
            Double newAverageRating = newTotalRating / (currentReviews - 1);

            product.setRating(newAverageRating);
            product.setReviews(currentReviews - 1);
        } else {
            // Reset to default values if this was the only rating
            product.setRating(0.0);
            product.setReviews(0);
        }

        productRepository.save(product);
    }
}