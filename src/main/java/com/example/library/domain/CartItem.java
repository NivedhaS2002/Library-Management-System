package com.example.library.domain;

import jakarta.persistence.*;

@Entity
@Table(
    name = "cart_item",
    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "book_book_id"})
)
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 🔥 FIX 1: EAGER FETCH
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // 🔥 FIX 2: EAGER FETCH
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "book_book_id", nullable = false)
    private BookRecord book;

    private int quantity = 1;

    public CartItem() {}

    public CartItem(User user, BookRecord book) {
        this.user = user;
        this.book = book;
    }

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public BookRecord getBook() {
		return book;
	}

	public void setBook(BookRecord book) {
		this.book = book;
	}

	public int getQuantity() {
		return quantity;
	}

	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}

    // getters & setters
}
