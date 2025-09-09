package com.shopnex.service;

import com.shopnex.dto.SellerStatsResponse;
import com.shopnex.model.*;
import com.shopnex.repository.OrderRepository;
import com.shopnex.repository.ProductRepository;
import com.shopnex.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SellerService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    public SellerStatsResponse getDashboardStats(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != UserRole.SELLER && user.getRole() != UserRole.ADMIN) {
            throw new RuntimeException("Access denied: Not a seller or admin");
        }

        List<Product> sellerProducts = productRepository.findBySellerId(user.getId());
        List<Order> sellerOrders = orderRepository.findOrdersWithSellerItems(user.getId());

        Long totalProducts = (long) sellerProducts.size();
        Long activeListings = sellerProducts.stream()
                .filter(p -> p.getStatus() == ProductStatus.ACTIVE)
                .count();

        // Count only completed order items for this seller
        Long totalSales = sellerOrders.stream()
                .flatMap(o -> o.getOrderItems().stream())
                .filter(item -> item.getProduct().getSeller().getId().equals(user.getId()))
                .filter(item -> item.getOrder().getStatus() == OrderStatus.COMPLETED)
                .count();

        Long pendingOrders = sellerOrders.stream()
                .filter(o -> o.getStatus() == OrderStatus.PENDING)
                .count();

        Long completedOrders = sellerOrders.stream()
                .filter(o -> o.getStatus() == OrderStatus.COMPLETED)
                .count();

        BigDecimal totalRevenue = sellerOrders.stream()
                .filter(o -> o.getStatus() == OrderStatus.COMPLETED)
                .map(o -> calculateSellerRevenueFromOrder(o, user.getId()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        YearMonth currentMonth = YearMonth.now();
        BigDecimal monthlyRevenue = sellerOrders.stream()
                .filter(o -> o.getStatus() == OrderStatus.COMPLETED)
                .filter(o -> {
                    LocalDateTime orderDate = o.getOrderDate();
                    return orderDate.getYear() == currentMonth.getYear() &&
                            orderDate.getMonth() == currentMonth.getMonth();
                })
                .map(o -> calculateSellerRevenueFromOrder(o, user.getId()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new SellerStatsResponse(
                totalProducts, totalSales, totalRevenue,
                activeListings, pendingOrders, completedOrders, monthlyRevenue);
    }

    public List<Map<String, Object>> getSellerProducts(String userEmail, ProductStatus status) {
        User seller = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Product> products;
        if (status != null) {
            products = productRepository.findBySellerIdAndStatus(seller.getId(), status);
        } else {
            products = productRepository.findBySellerId(seller.getId());
        }

        return products.stream()
                .map(this::convertProductToMap)
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> getSellerOrders(String userEmail, OrderStatus status) {
        User seller = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Order> orders;
        if (status != null) {
            orders = orderRepository.findOrdersWithSellerItemsAndStatus(seller.getId(), status);
        } else {
            orders = orderRepository.findOrdersWithSellerItems(seller.getId());
        }

        System.out.println("Found " + orders.size() + " orders for seller: " + seller.getEmail());
        return orders.stream()
                .map(order -> {
                    try {
                        return convertOrderToMap(order, seller.getId());
                    } catch (Exception e) {
                        System.err.println("Error mapping order: " + e.getMessage());
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    public Map<String, Object> updateProductStatus(String userEmail, Long productId, ProductStatus status) {
        User seller = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (!product.getSeller().getId().equals(seller.getId())) {
            throw new RuntimeException("Product not found");
        }

        product.setStatus(status);
        Product updatedProduct = productRepository.save(product);

        return convertProductToMap(updatedProduct);
    }

    public void deleteProduct(String userEmail, Long productId) {
        User seller = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (!product.getSeller().getId().equals(seller.getId())) {
            throw new RuntimeException("Product not found");
        }

        productRepository.delete(product);
    }

    public Map<String, Object> getSalesAnalytics(String userEmail) {
        User seller = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Product> sellerProducts = productRepository.findBySellerId(seller.getId());
        List<Order> sellerOrders = orderRepository.findOrdersWithSellerItems(seller.getId());

        Map<String, Object> analytics = new HashMap<>();

        analytics.put("totalProducts", sellerProducts.size());
        analytics.put("activeProducts", sellerProducts.stream()
                .filter(p -> p.getStatus() == ProductStatus.ACTIVE).count());
        analytics.put("averageRating", sellerProducts.stream()
                .mapToDouble(Product::getRating).average().orElse(0.0));
        analytics.put("totalViews", sellerProducts.stream()
                .mapToInt(Product::getReviews).sum());

        BigDecimal totalRevenue = sellerOrders.stream()
                .filter(o -> o.getStatus() == OrderStatus.COMPLETED)
                .map(o -> calculateSellerRevenueFromOrder(o, seller.getId()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        analytics.put("totalRevenue", totalRevenue);

        String topCategory = sellerProducts.stream()
                .collect(Collectors.groupingBy(Product::getCategory, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("None");
        analytics.put("topCategory", topCategory);

        List<Map<String, Object>> recentSales = sellerOrders.stream()
                .filter(o -> o.getStatus() == OrderStatus.COMPLETED)
                .sorted(Comparator.comparing(Order::getOrderDate).reversed())
                .limit(5)
                .map(order -> convertOrderToMap(order, seller.getId()))
                .collect(Collectors.toList());
        analytics.put("recentSales", recentSales);

        return analytics;
    }

    // Only sum revenue for this seller's items in the order
    private BigDecimal calculateSellerRevenueFromOrder(Order order, Long sellerId) {
        return order.getOrderItems().stream()
                .filter(item -> item.getProduct().getSeller().getId().equals(sellerId))
                .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Map<String, Object> convertProductToMap(Product product) {
        Map<String, Object> productMap = new HashMap<>();
        productMap.put("id", product.getId());
        productMap.put("name", product.getName());
        productMap.put("description", product.getDescription());
        productMap.put("price", product.getPrice());

        String imageUrl = product.getImages() != null && !product.getImages().isEmpty()
                ? product.getImages().get(0)
                : null;
        productMap.put("image", imageUrl);

        productMap.put("category", product.getCategory());
        productMap.put("rating", product.getRating());
        productMap.put("reviews", product.getReviews());
        productMap.put("status", product.getStatus());
        productMap.put("stock", product.getStock());
        productMap.put("condition", product.getCondition());
        productMap.put("freeShipping", product.getFreeShipping());
        productMap.put("shippingCost", product.getShippingCost());
        productMap.put("createdAt", product.getCreatedAt());
        return productMap;
    }

    // Only include this seller's items in the order map
    private Map<String, Object> convertOrderToMap(Order order, Long sellerId) {
        Map<String, Object> orderMap = new HashMap<>();
        orderMap.put("id", order.getId());
        orderMap.put("status", order.getStatus());
        orderMap.put("totalAmount", order.getTotalAmount());
        orderMap.put("shippingAddress", order.getShippingAddress());
        orderMap.put("paymentMethod", order.getPaymentMethod());
        orderMap.put("orderDate", order.getOrderDate());
        orderMap.put("updatedAt", order.getUpdatedAt());

        // Add customer info safely
        Map<String, Object> customerInfo = new HashMap<>();
        if (order.getCustomer() != null) {
            customerInfo.put("id", order.getCustomer().getId());
            customerInfo.put("firstName", order.getCustomer().getFirstName());
            customerInfo.put("lastName", order.getCustomer().getLastName());
            customerInfo.put("email", order.getCustomer().getEmail());
        }
        orderMap.put("customer", customerInfo);

        // Add only the seller's order items
        List<Map<String, Object>> items = new ArrayList<>();
        if (order.getOrderItems() != null) {
            for (OrderItem item : order.getOrderItems()) {
                if (item.getProduct().getSeller().getId().equals(sellerId)) {
                    try {
                        items.add(convertOrderItemToMap(item));
                    } catch (Exception e) {
                        System.err.println("Error mapping order item: " + e.getMessage());
                    }
                }
            }
        }
        orderMap.put("items", items);

        return orderMap;
    }

    private Map<String, Object> convertOrderItemToMap(OrderItem orderItem) {
        Map<String, Object> itemMap = new HashMap<>();
        itemMap.put("id", orderItem.getId());
        if (orderItem.getProduct() != null) {
            itemMap.put("productId", orderItem.getProduct().getId());
            itemMap.put("productName", orderItem.getProduct().getName());
            String imageUrl = (orderItem.getProduct().getImages() != null && !orderItem.getProduct().getImages().isEmpty())
                    ? orderItem.getProduct().getImages().get(0)
                    : null;
            itemMap.put("productImage", imageUrl);
        } else {
            itemMap.put("productId", null);
            itemMap.put("productName", null);
            itemMap.put("productImage", null);
        }
        itemMap.put("quantity", orderItem.getQuantity());
        itemMap.put("unitPrice", orderItem.getUnitPrice());
        itemMap.put("totalPrice", orderItem.getUnitPrice().multiply(BigDecimal.valueOf(orderItem.getQuantity())));
        return itemMap;
    }
}