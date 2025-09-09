package com.shopnex.service;

import com.shopnex.dto.CreateOrderRequest;
import com.shopnex.dto.OrderItemRequest;
import com.shopnex.dto.OrderItemResponse;
import com.shopnex.dto.OrderResponse;
import com.shopnex.model.Order;
import com.shopnex.model.OrderItem;
import com.shopnex.model.Product;
import com.shopnex.model.ProductStatus;
import com.shopnex.model.User;
import com.shopnex.repository.OrderRepository;
import com.shopnex.repository.ProductRepository;
import com.shopnex.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.shopnex.model.OrderStatus;
import jakarta.mail.MessagingException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private EmailService emailService;

    @Transactional
    public OrderResponse createOrder(String userEmail, CreateOrderRequest request) {
        System.out.println("=== CREATE ORDER DEBUG ===");
        System.out.println("CreateOrderRequest phoneNumber: " + request.getPhoneNumber());

        validateOrderRequest(request);

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        validateProductsAndStock(request.getItems());

        Order order = new Order();
        order.setCustomer(user);
        order.setOrderNumber(generateUniqueOrderNumber());
        order.setStatus(OrderStatus.PENDING);
        order.setShippingAddress(request.getShippingAddress());
        order.setPhoneNumber(request.getPhoneNumber());
        order.setPaymentMethod(request.getPaymentMethod());

        System.out.println("Order phoneNumber before save: " + order.getPhoneNumber());

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OrderItemRequest itemRequest : request.getItems()) {
            Product product = productRepository.findById(itemRequest.getProductId()).get();

            int currentStock = product.getStock();
            int requestedQuantity = itemRequest.getQuantity();

            if (currentStock < requestedQuantity) {
                throw new RuntimeException("Insufficient stock for product: " + product.getName() +
                        ". Available: " + currentStock + ", Requested: " + requestedQuantity);
            }

            int newStock = currentStock - requestedQuantity;
            product.setStock(newStock);
            productRepository.save(product);

            OrderItem orderItem = new OrderItem(product, itemRequest.getQuantity(), itemRequest.getPrice());
            order.addOrderItem(orderItem);
            totalAmount = totalAmount.add(orderItem.getSubtotal());
        }

        order.setTotalAmount(totalAmount);
        Order savedOrder = orderRepository.save(order);

        System.out.println("Saved order phoneNumber: " + savedOrder.getPhoneNumber());

        // Send order placed email
        sendOrderStatusEmail(savedOrder, "Order Placed Successfully!");

        return convertToOrderResponse(savedOrder);
    }

    public List<OrderResponse> getUserOrders(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Order> orders = orderRepository.findByCustomerIdOrderByCreatedAtDesc(user.getId());
        return orders.stream()
                .map(this::convertToOrderResponse)
                .collect(Collectors.toList());
    }

    public OrderResponse getOrderById(String userEmail, Long orderId) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (!order.getCustomer().getId().equals(user.getId())) {
            throw new RuntimeException("Order not found");
        }

        return convertToOrderResponse(order);
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        validateStatusTransition(order.getStatus(), status);

        order.setStatus(status);
        order.setUpdatedAt(LocalDateTime.now());
        Order updatedOrder = orderRepository.save(order);

        // Send email for status update
        String subject = getSubjectForStatus(status);
        sendOrderStatusEmail(updatedOrder, subject);

        return convertToOrderResponse(updatedOrder);
    }

    @Transactional
    public OrderResponse cancelOrder(String userEmail, Long orderId) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (!order.getCustomer().getId().equals(user.getId())) {
            throw new RuntimeException("Order not found");
        }

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new RuntimeException("Order cannot be cancelled. Current status: " + order.getStatus());
        }

        for (OrderItem item : order.getOrderItems()) {
            Product product = item.getProduct();
            int currentStock = product.getStock();
            int restoreQuantity = item.getQuantity();

            product.setStock(currentStock + restoreQuantity);
            productRepository.save(product);
        }

        order.setStatus(OrderStatus.CANCELLED);
        Order updatedOrder = orderRepository.save(order);

        // Send order cancelled email
        sendOrderStatusEmail(updatedOrder, "Order Cancelled");

        return convertToOrderResponse(updatedOrder);
    }

    // --- Helper methods for email notifications ---

    private void sendOrderStatusEmail(Order order, String subject) {
        User user = order.getCustomer();
        Map<String, Object> variables = new HashMap<>();
        variables.put("userName", user.getName());
        variables.put("orderStatus", order.getStatus().toString());
        variables.put("orderId", order.getOrderNumber());

        try {
            emailService.sendOrderStatusEmail(
                    user.getEmail(),
                    subject,
                    "order-status-update", // Thymeleaf template name (without .html)
                    variables
            );
        } catch (MessagingException e) {
            System.err.println("Failed to send order status email: " + e.getMessage());
        }
    }

    private String getSubjectForStatus(OrderStatus status) {
        switch (status) {
            case PENDING: return "Order Placed Successfully!";
            case PROCESSING: return "Your Order is Now Processing";
            case SHIPPED: return "Your Order Has Shipped!";
            case COMPLETED: return "Order Delivered";
            case CANCELLED: return "Order Cancelled";
            default: return "Order Status Update";
        }
    }

    // --- Validation and conversion methods ---

    private void validateOrderRequest(CreateOrderRequest request) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new RuntimeException("Order must contain at least one item");
        }

        if (request.getShippingAddress() == null || request.getShippingAddress().trim().isEmpty()) {
            throw new RuntimeException("Shipping address is required");
        }

        if (request.getPhoneNumber() == null || request.getPhoneNumber().trim().isEmpty()) {
            throw new RuntimeException("Phone number is required");
        }

        if (request.getPaymentMethod() == null || request.getPaymentMethod().trim().isEmpty()) {
            throw new RuntimeException("Payment method is required");
        }

        // Validate payment method
        String validMethods = "Card,MobileMoney,Cash";
        if (!validMethods.contains(request.getPaymentMethod())) {
            throw new RuntimeException("Invalid payment method. Valid methods: " + validMethods);
        }
    }

    private void validateProductsAndStock(List<OrderItemRequest> items) {
        for (OrderItemRequest itemRequest : items) {
            Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found: " + itemRequest.getProductId()));

            if (product.getStatus() != ProductStatus.ACTIVE) {
                throw new RuntimeException("Product not available: " + product.getName());
            }

            if (product.getStock() <= 0) {
                throw new RuntimeException("Product out of stock: " + product.getName());
            }

            if (product.getStock() < itemRequest.getQuantity()) {
                throw new RuntimeException("Insufficient stock for product: " + product.getName() +
                        ". Available: " + product.getStock() + ", Requested: " + itemRequest.getQuantity());
            }

            if (itemRequest.getQuantity() <= 0) {
                throw new RuntimeException("Quantity must be greater than 0 for product: " + product.getName());
            }

            if (itemRequest.getQuantity() > 99) {
                throw new RuntimeException("Maximum quantity per item is 99 for product: " + product.getName());
            }
        }
    }

    private void validateStatusTransition(OrderStatus currentStatus, OrderStatus newStatus) {
        if (currentStatus == OrderStatus.PENDING) {
            if (newStatus != OrderStatus.PROCESSING && newStatus != OrderStatus.CANCELLED) {
                throw new RuntimeException("Invalid status transition from PENDING to " + newStatus);
            }
        } else if (currentStatus == OrderStatus.PROCESSING) {
            if (newStatus != OrderStatus.SHIPPED && newStatus != OrderStatus.CANCELLED) {
                throw new RuntimeException("Invalid status transition from PROCESSING to " + newStatus);
            }
        } else if (currentStatus == OrderStatus.SHIPPED) {
            if (newStatus != OrderStatus.COMPLETED) {
                throw new RuntimeException("Invalid status transition from SHIPPED to " + newStatus);
            }
        } else if (currentStatus == OrderStatus.COMPLETED || currentStatus == OrderStatus.CANCELLED) {
            throw new RuntimeException("Cannot change status of " + currentStatus + " order");
        }
    }

    private String generateUniqueOrderNumber() {
        String orderNumber;
        do {
            orderNumber = "ORD-" + System.currentTimeMillis() + "-" + (int)(Math.random() * 1000);
        } while (orderRepository.existsByOrderNumber(orderNumber));
        return orderNumber;
    }

    private OrderResponse convertToOrderResponse(Order order) {
        List<OrderItemResponse> itemResponses = order.getOrderItems().stream()
                .map(this::convertToOrderItemResponse)
                .collect(Collectors.toList());

        return new OrderResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getStatus(),
                order.getTotalAmount(),
                order.getShippingAddress(),
                order.getPhoneNumber(),
                order.getPaymentMethod(),
                order.getCreatedAt(),
                order.getUpdatedAt(),
                itemResponses
        );
    }

    private OrderItemResponse convertToOrderItemResponse(OrderItem orderItem) {
        String imageUrl = orderItem.getProduct().getImages() != null && !orderItem.getProduct().getImages().isEmpty()
                ? orderItem.getProduct().getImages().get(0)
                : null;

        return new OrderItemResponse(
                orderItem.getId(),
                orderItem.getProduct().getId(),
                orderItem.getProduct().getName(),
                imageUrl,
                orderItem.getQuantity(),
                orderItem.getPrice(),
                orderItem.getSubtotal()
        );
    }
}