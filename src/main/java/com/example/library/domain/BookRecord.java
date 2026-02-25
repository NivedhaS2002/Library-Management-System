package com.example.library.domain;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "books")
public class BookRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long bookId;

    private String title;
    private String author;
    private Integer publicationYear;
    private String genre;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    @ManyToOne
    @JoinColumn(name = "created_by")
    private User createdBy;
    @Enumerated(EnumType.STRING)
    private BookStatus status;
    @ManyToOne
    @JoinColumn(name = "parent_book_id")
    private BookRecord parentBook;
    private String imageUrl;
    private String previewPdfUrl;
    private String fullPdfUrl;

    
    public String getPreviewPdfUrl() {
        return previewPdfUrl;
    }

    public void setPreviewPdfUrl(String previewPdfUrl) {
        this.previewPdfUrl = previewPdfUrl;
    }

    public String getFullPdfUrl() {
        return fullPdfUrl;
    }

    public void setFullPdfUrl(String fullPdfUrl) {
        this.fullPdfUrl = fullPdfUrl;
    }


    
    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    
    
    public BookRecord getParentBook() {
        return parentBook;
    }

    public void setParentBook(BookRecord parentBook) {
        this.parentBook = parentBook;
    }

    
    public BookStatus getStatus() {
        return status;
    }

    public void setStatus(BookStatus status) {
        this.status = status;
    }


    public User getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(User createdBy) {
		this.createdBy = createdBy;
	}

	@PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();}
    public BookRecord() {
    }

    

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public Integer getPublicationYear() {
        return publicationYear;
    }

    public void setPublicationYear(Integer publicationYear) {
        this.publicationYear = publicationYear;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }
}


