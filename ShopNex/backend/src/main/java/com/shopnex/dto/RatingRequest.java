package com.shopnex.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class RatingRequest {

    @JsonProperty("rating")
    private Integer rating;

    @JsonProperty("reviewText")
    private String reviewText;

    // Constructors
    public RatingRequest() {}

    public RatingRequest(Integer rating, String reviewText) {
        this.rating = rating;
        this.reviewText = reviewText;
    }

    // Getters and Setters
    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getReviewText() {
        return reviewText;
    }

    public void setReviewText(String reviewText) {
        this.reviewText = reviewText;
    }
}