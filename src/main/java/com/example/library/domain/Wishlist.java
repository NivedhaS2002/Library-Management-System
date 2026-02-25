package com.example.library.domain;

import jakarta.persistence.*;

@Entity
@Table(
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"user_id", "book_id"}
    )
)
public class Wishlist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    private BookRecord book;

    // constructors
    public Wishlist() {}

    public Wishlist(User user, BookRecord book) {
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

    // getters & setters
}
