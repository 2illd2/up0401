package com.example.pract.repository;

import com.example.pract.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Integer> {
    List<Order> findByUserUsernameOrderByCreatedAtDesc(String username);
}