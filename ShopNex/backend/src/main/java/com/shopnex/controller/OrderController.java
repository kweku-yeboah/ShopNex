package com.shopnex.controller;

import com.shopnex.dto.CreateOrderRequest;
import com.shopnex.dto.OrderResponse;
import com.shopnex.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.shopnex.model.OrderStatus;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            Authentication authentication,
            @RequestBody CreateOrderRequest request) {
        try {
            System.out.println("Create order request received");
            System.out.println("User email: " + authentication.getName());
            System.out.println("Request: " + request);

            String userEmail = authentication.getName();
            OrderResponse order = orderService.createOrder(userEmail, request);

            System.out.println("Order created successfully: " + order.getOrderNumber());
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            System.err.println("Error creating order: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getUserOrders(Authentication authentication) {
        try {
            System.out.println("Get user orders request received");
            System.out.println("User email: " + authentication.getName());

            String userEmail = authentication.getName();
            List<OrderResponse> orders = orderService.getUserOrders(userEmail);

            System.out.println("Found " + orders.size() + " orders");
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            System.err.println("Error getting user orders: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrderById(
            Authentication authentication,
            @PathVariable Long orderId) {
        try {
            System.out.println("Get order by ID request received");
            System.out.println("User email: " + authentication.getName());
            System.out.println("Order ID: " + orderId);

            String userEmail = authentication.getName();
            OrderResponse order = orderService.getOrderById(userEmail, orderId);

            System.out.println("Order found: " + order.getOrderNumber());
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            System.err.println("Error getting order by ID: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @PutMapping("/{orderId}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestParam OrderStatus status) {
        try {
            System.out.println("Update order status request received");
            System.out.println("Order ID: " + orderId);
            System.out.println("New status: " + status);

            OrderResponse order = orderService.updateOrderStatus(orderId, status);

            System.out.println("Order status updated successfully");
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            System.err.println("Error updating order status: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    // NEW: Cancel order endpoint
    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(
            Authentication authentication,
            @PathVariable Long orderId) {
        try {
            System.out.println("Cancel order request received");
            System.out.println("User email: " + authentication.getName());
            System.out.println("Order ID: " + orderId);

            String userEmail = authentication.getName();
            OrderResponse order = orderService.cancelOrder(userEmail, orderId);

            System.out.println("Order cancelled successfully");
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            System.err.println("Error cancelling order: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
}