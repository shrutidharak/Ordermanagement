package com.automovill.ordermanagement.repository;

import com.automovill.ordermanagement.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    //  Correct mapping (user.id)
    List<Order> findByUser_Id(Long userId);

    //  Status filter
    List<Order> findByStatus(String status);
}