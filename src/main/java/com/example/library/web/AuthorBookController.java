package com.example.library.web;

import com.example.library.domain.BookRecord;
import com.example.library.service.AuthorBookService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/author/books")
public class AuthorBookController {

    private final AuthorBookService authorBookService;

    public AuthorBookController(AuthorBookService authorBookService) {
        this.authorBookService = authorBookService;
    }

    @GetMapping
    public Page<BookRecord> getAuthorBooks(
            @RequestParam String author,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        return authorBookService.getBooksByAuthor(author, page, size);
    }
}
