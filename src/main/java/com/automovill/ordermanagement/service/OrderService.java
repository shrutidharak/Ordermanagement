package com.automovill.ordermanagement.service;

import com.automovill.ordermanagement.entity.Order;
import com.automovill.ordermanagement.entity.User;
import com.automovill.ordermanagement.repository.OrderRepository;
import com.automovill.ordermanagement.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public OrderService(OrderRepository orderRepository, UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    //  CREATE ORDER
    public Order createOrder(Long userId, Order order) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        order.setUser(user);
        order.setCreatedAt(LocalDateTime.now());
        order.setStatus("CREATED");

        return orderRepository.save(order);
    }

    // GET ORDER BY ID
    public Order getOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }

    //  GET ALL ORDERS
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    //  CANCEL ORDER
    public void cancelOrder(Long id) {
        Order order = getOrder(id);
        order.setStatus("CANCELLED");
        orderRepository.save(order);
    }

    //  GET ORDERS BY USER (FIXED)
    public List<Order> getOrdersByUser(Long userId) {
        return orderRepository.findByUser_Id(userId);
    }

    //  GET ORDERS BY STATUS
    public List<Order> getOrdersByStatus(String status) {
        return orderRepository.findByStatus(status);
    }
}