package com.example.library.repository;

import com.example.library.domain.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUserEmailOrderByOrderDateDesc(String userEmail);
    List<Order> findByUserEmail(String userEmail);


}
