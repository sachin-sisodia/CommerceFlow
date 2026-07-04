package com.commerceflow.orderservice.service;

import com.commerceflow.orderservice.client.ProductClient;
import com.commerceflow.orderservice.model.Order;
import com.commerceflow.orderservice.model.ProductResponse;
import com.commerceflow.orderservice.repository.OrderRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductClient productClient;

    @CircuitBreaker(name = "productService", fallbackMethod = "createOrderFallback")
    public Order createOrder(Order order) {
        ProductResponse product = productClient.getProductById(order.getProductId());
        
        order.setTotalPrice(product.getPrice() * order.getQuantity());
        order.setStatus("PENDING");
        
        return orderRepository.save(order);
    }

    // Fallback method - called when circuit breaker is OPEN or call fails
    public Order createOrderFallback(Order order, Throwable t) {
        order.setStatus("FAILED_PRODUCT_SERVICE_UNAVAILABLE");
        order.setTotalPrice(0.0);
        return orderRepository.save(order);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }

    public List<Order> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserId(userId);
    }

    public Order updateOrderStatus(Long id, String status) {
        return orderRepository.findById(id).map(order -> {
            order.setStatus(status);
            return orderRepository.save(order);
        }).orElseThrow(() -> new RuntimeException("Order not found"));
    }
}