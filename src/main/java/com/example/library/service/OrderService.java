package com.example.library.service;

import com.example.library.domain.CartItem;
import com.example.library.domain.Order;
import com.example.library.domain.OrderItem;
import com.example.library.domain.User;
import com.example.library.repository.CartItemRepository;
import com.example.library.repository.OrderItemRepository;
import com.example.library.repository.OrderRepository;

import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderRepository orderRepo;
    private final OrderItemRepository orderItemRepository;
    private final CartItemRepository cartItemRepository;
    private final EmailService emailService;

    
    public OrderService(OrderRepository orderRepo, OrderItemRepository orderItemRepository, CartItemRepository cartItemRepository, EmailService emailService) {
        this.orderRepo = orderRepo;
		this.orderItemRepository = orderItemRepository;
		this.cartItemRepository = cartItemRepository;
		this.emailService = emailService;
    }

    public void createOrder(String email, List<CartItem> cartItems) {

        Order order = new Order();
        order.setUserEmail(email);
        order.setStatus("PLACED");
        order.setOrderDate(LocalDateTime.now());

        for (CartItem cartItem : cartItems) {

            if (cartItem == null || cartItem.getBook() == null) continue;

            OrderItem item = new OrderItem();
            item.setBook(cartItem.getBook());
            item.setQuantity(cartItem.getQuantity());
            item.setOrder(order);

            order.getItems().add(item);
        }

        orderRepo.save(order);
    }

    
    public List<Order> getUserOrders(String email) {
        return orderRepo.findByUserEmail(email);
    }
    @Transactional
    public void deleteOrderItem(Long itemId) {
        orderItemRepository.deleteById(itemId);
    }
    @Transactional
    public void placeOrder(User user) {

        List<CartItem> cartItems = cartItemRepository.findByUser(user);

        if (cartItems == null || cartItems.isEmpty()) {
            return;
        }

        // 1️⃣ Create ONE order
        Order order = new Order();
        order.setUserEmail(user.getEmail());   // ✅ MATCHES ENTITY
        order.setStatus("PLACED");
        order.setOrderDate(LocalDateTime.now());

        // 2️⃣ Convert CartItems → OrderItems
        for (CartItem cartItem : cartItems) {

            if (cartItem.getBook() == null) continue;

            OrderItem orderItem = new OrderItem();
            orderItem.setBook(cartItem.getBook());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setOrder(order);

            // 🔥 VERY IMPORTANT
            order.getItems().add(orderItem);
        }

        // 3️⃣ Save order + items
     // 3️⃣ Save order + items
        Order savedOrder = orderRepo.save(order);

        // ✉️ SEND CONFIRMATION EMAIL HERE
        String subject = "Order Confirmation - Order #" + savedOrder.getId();

        StringBuilder body = new StringBuilder();
        body.append("Hello ").append(user.getName()).append(",\n\n");
        body.append("Thank you for your purchase!\n\n");
        body.append("Order ID: ").append(savedOrder.getId()).append("\n");
        body.append("Order Date: ").append(savedOrder.getOrderDate()).append("\n\n");
        body.append("Books Purchased:\n");

        for (OrderItem item : savedOrder.getItems()) {
            body.append("- ")
                .append(item.getBook().getTitle())
                .append(" (Qty: ")
                .append(item.getQuantity())
                .append(")\n");
        }

        body.append("\nHappy Reading 📚");
        body.append("\nLibrary Team");

        emailService.sendMail(
                savedOrder.getUserEmail(),
                subject,
                body.toString()
        );

        // 4️⃣ Clear cart
        cartItemRepository.deleteAll(cartItems);

    }
    public Map<String, List<Order>> getOrdersGroupedByUser() {
        return orderRepo.findAll().stream()
            .collect(Collectors.groupingBy(Order::getUserEmail));
    }
    public boolean hasPurchased(String email, Long bookId) {
        return orderItemRepository
                .existsByOrder_UserEmailAndBook_BookId(email, bookId);
    }




}
