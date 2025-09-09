package com.shopnex.dto;

import java.math.BigDecimal;

public class SellerStatsResponse {
    private Long totalProducts;
    private Long totalSales;
    private BigDecimal totalRevenue;
    private Long activeListings;
    private Long pendingOrders;
    private Long completedOrders;
    private BigDecimal monthlyRevenue;

    public SellerStatsResponse() {
    }

    public SellerStatsResponse(Long totalProducts, Long totalSales, BigDecimal totalRevenue,
                               Long activeListings, Long pendingOrders, Long completedOrders,
                               BigDecimal monthlyRevenue) {
        this.totalProducts = totalProducts;
        this.totalSales = totalSales;
        this.totalRevenue = totalRevenue;
        this.activeListings = activeListings;
        this.pendingOrders = pendingOrders;
        this.completedOrders = completedOrders;
        this.monthlyRevenue = monthlyRevenue;
    }

    // Getters and Setters
    public Long getTotalProducts() {
        return totalProducts;
    }

    public void setTotalProducts(Long totalProducts) {
        this.totalProducts = totalProducts;
    }

    public Long getTotalSales() {
        return totalSales;
    }

    public void setTotalSales(Long totalSales) {
        this.totalSales = totalSales;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public Long getActiveListings() {
        return activeListings;
    }

    public void setActiveListings(Long activeListings) {
        this.activeListings = activeListings;
    }

    public Long getPendingOrders() {
        return pendingOrders;
    }

    public void setPendingOrders(Long pendingOrders) {
        this.pendingOrders = pendingOrders;
    }

    public Long getCompletedOrders() {
        return completedOrders;
    }

    public void setCompletedOrders(Long completedOrders) {
        this.completedOrders = completedOrders;
    }

    public BigDecimal getMonthlyRevenue() {
        return monthlyRevenue;
    }

    public void setMonthlyRevenue(BigDecimal monthlyRevenue) {
        this.monthlyRevenue = monthlyRevenue;
    }
}