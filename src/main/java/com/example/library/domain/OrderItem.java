package com.example.library.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "book_book_id", nullable = false)
    private BookRecord book;

    @Column(nullable = false)
    private int quantity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    // 🔹 REQUIRED BY JPA
    public OrderItem() {
    }

    // 🔹 CONVENIENCE CONSTRUCTOR (OPTIONAL BUT GOOD)
    public OrderItem(BookRecord book, int quantity, Order order) {
        this.book = book;
        this.quantity = quantity;
        this.order = order;
    }

    // ========= GETTERS =========

    public Long getId() {
        return id;
    }

    public BookRecord getBook() {
        return book;
    }

    public int getQuantity() {
        return quantity;
    }

    public Order getOrder() {
        return order;
    }

    // ========= SETTERS =========

    public void setId(Long id) {
        this.id = id;
    }

    public void setBook(BookRecord book) {
        this.book = book;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setOrder(Order order) {
        this.order = order;
    }
}
