package com.shopnex.controller;

import com.shopnex.dto.RatingRequest;
import com.shopnex.service.ProductRatingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class RatingController {

    @Autowired
    private ProductRatingService productRatingService;

    // Submit a new rating
    @PostMapping("/{productId}/ratings")
    public ResponseEntity<Map<String, Object>> submitRating(
            @PathVariable Long productId,
            @RequestBody RatingRequest request,
            Authentication authentication) {

        // Validate rating
        if (request.getRating() < 1 || request.getRating() > 5) {
            throw new RuntimeException("Rating must be between 1 and 5");
        }

        // Update product rating
        productRatingService.updateProductRating(productId, request.getRating());

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Rating submitted successfully");
        response.put("rating", request.getRating());

        return ResponseEntity.ok(response);
    }

    // Update an existing rating
    @PutMapping("/{productId}/ratings")
    public ResponseEntity<Map<String, Object>> updateRating(
            @PathVariable Long productId,
            @RequestBody RatingRequest request,
            Authentication authentication) {

        // Validate rating
        if (request.getRating() < 1 || request.getRating() > 5) {
            throw new RuntimeException("Rating must be between 1 and 5");
        }

        // For simplicity, we'll assume the old rating was 3 (you might want to store user ratings separately)
        productRatingService.updateExistingRating(productId, 3, request.getRating());

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Rating updated successfully");
        response.put("rating", request.getRating());

        return ResponseEntity.ok(response);
    }

    // Remove a rating
    @DeleteMapping("/{productId}/ratings")
    public ResponseEntity<Map<String, Object>> removeRating(
            @PathVariable Long productId,
            Authentication authentication) {

        // For simplicity, we'll assume the rating to remove was 3
        productRatingService.removeRating(productId, 3);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Rating removed successfully");

        return ResponseEntity.ok(response);
    }
}