package com.example.library.repository;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.library.domain.OrderItem;

public interface OrderItemRepository
        extends JpaRepository<OrderItem, Long> {
	   boolean existsByOrder_UserEmailAndBook_BookId(
	            String userEmail,
	            Long bookId
	    );;
}
