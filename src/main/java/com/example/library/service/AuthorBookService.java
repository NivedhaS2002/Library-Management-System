package com.example.library.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.example.library.domain.BookRecord;
import com.example.library.repository.BookStoreRepository;

@Service
public class AuthorBookService {

    private final BookStoreRepository bookStoreRepository;

    public AuthorBookService(BookStoreRepository bookStoreRepository) {
        this.bookStoreRepository = bookStoreRepository;
    }

    public Page<BookRecord> getBooksByAuthor(
            String author,
            int page,
            int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return bookStoreRepository.findByAuthor(author, pageable);
    }
}
