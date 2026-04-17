package com.automovill.ordermanagement.controller;

import com.automovill.ordermanagement.entity.Order;
import lombok.Data;

@Data
public class OrderRequest {

    private String productName;
    private int quantity;
    private double price;
    private String status;
    private Long userId;

    public Order toOrder() {
        Order order = new Order();
        order.setProductName(productName);
        order.setQuantity(quantity);
        order.setPrice(price);
        order.setStatus(status);
        return order;
    }
}