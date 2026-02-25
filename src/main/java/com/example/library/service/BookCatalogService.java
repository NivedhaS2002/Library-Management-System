package com.example.library.service;

import com.example.library.domain.BookRecord;
import com.example.library.domain.BookStatus;
import com.example.library.repository.BookStoreRepository;
import com.example.library.util.PdfUtil;

import jakarta.servlet.http.HttpServletResponse;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class BookCatalogService {

    private final BookStoreRepository repository;

    public BookCatalogService(BookStoreRepository repository) {
        this.repository = repository;
    }

    /* ===============================
       BASIC CRUD
    ================================ */
    public BookRecord save(BookRecord book) {
        return repository.save(book);
    }

    public BookRecord findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found"));
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public List<BookRecord> findByStatus(BookStatus status) {
        return repository.findByStatus(status);
    }

    /* ===============================
       APPROVED FILTERING (SAFE)
    ================================ */
    public List<BookRecord> findAllApproved(String author, String genre) {

        if (author != null && !author.isBlank()
                && genre != null && !genre.isBlank()) {
            return repository
                .findByAuthorContainingIgnoreCaseAndGenreContainingIgnoreCaseAndStatus(
                        author, genre, BookStatus.APPROVED);
        }

        if (author != null && !author.isBlank()) {
            return repository
                .findByAuthorContainingIgnoreCaseAndStatus(
                        author, BookStatus.APPROVED);
        }

        if (genre != null && !genre.isBlank()) {
            return repository
                .findByGenreContainingIgnoreCaseAndStatus(
                        genre, BookStatus.APPROVED);
        }

        return repository.findByStatus(BookStatus.APPROVED)
                .stream()
                .filter(Objects::nonNull)
                .toList();

    }

    /* ===============================
       ADMIN – ALL BOOKS
    ================================ */
    public List<BookRecord> findAll(String author, String genre) {

        if (author != null && genre != null) {
            return repository
                .findByAuthorContainingIgnoreCaseAndGenreContainingIgnoreCase(author, genre);
        }

        if (author != null) {
            return repository.findByAuthorContainingIgnoreCase(author);
        }

        if (genre != null) {
            return repository.findByGenreContainingIgnoreCase(genre);
        }

        return repository.findAll();
    }

    /* ===============================
       PDF – FILTERED
    ================================ */
    public void generateFilteredPdf(
            String author,
            String genre,
            HttpServletResponse response) {

        boolean authorEmpty = (author == null || author.trim().isEmpty());
        boolean genreEmpty  = (genre == null || genre.trim().isEmpty());

        if (authorEmpty && genreEmpty) {
            throw new IllegalArgumentException(
                "At least one filter (author or genre) must be applied"
            );
        }

        List<BookRecord> books = findAllApproved(author, genre);

        PdfUtil.generateBooksTablePdf(
            "Filtered Books",
            books,
            response
        );
    }

    /* ===============================
       PDF – SINGLE BOOK
    ================================ */
    public void generateSingleBookPdf(
            Long id,
            HttpServletResponse response) {

        BookRecord book = findById(id);
        PdfUtil.generateSingleBookPdf(book, response);
    }

    /* ===============================
       PDF – BULK
    ================================ */
    public void generateBulkPdf(HttpServletResponse response) {

        List<BookRecord> books =
                repository.findByStatus(BookStatus.APPROVED);

        PdfUtil.generateBooksTablePdf("Books Catalog", books, response);
    }
    public Page<BookRecord> findAllApprovedPaged(
            String author,
            String genre,
            int page,
            int size
    ) {
        Pageable pageable = PageRequest.of(page, size);

        if (author != null && !author.isBlank()) {
            return repository.findByAuthorAndStatus(author, BookStatus.APPROVED, pageable);
        }

        return repository
                .findByStatus(BookStatus.APPROVED, pageable);
    }
   
    public List<BookRecord> findRecommendedBooks(
            String genre,
            Long currentBookId
    ) {
        return repository
                .findTop5ByGenreAndBookIdNotAndStatus(
                        genre,
                        currentBookId,
                        BookStatus.APPROVED
                );
    }
    public List<BookRecord> findRecommendedByGenreAndYear(
            String genre,
            Integer year,
            Long bookId
    ) {
        return repository
                .findByGenreAndPublicationYearAndStatusAndBookIdNot(
                        genre,
                        year,
                        BookStatus.APPROVED,
                        bookId,
                        PageRequest.of(0, 6)
                )
                .getContent();
    }
    public List<BookRecord> findRecommendedByGenreOrYear(
            String genre,
            Integer year,
            Long bookId
    ) {
        return repository
                .findByStatusAndBookIdNotAndGenreIgnoreCaseOrStatusAndBookIdNotAndPublicationYear(
                        BookStatus.APPROVED,
                        bookId,
                        genre,
                        BookStatus.APPROVED,
                        bookId,
                        year,
                        PageRequest.of(0, 6)
                )
                .getContent();
    }
    public List<BookRecord> getRoundRobinRecommendations(
            String genre,
            Integer year,
            Long currentBookId
    ) {

        // 1️⃣ Fetch different recommendation pools
        List<BookRecord> genreBooks =
                repository.findTop10ByGenreAndStatusAndBookIdNot(
                        genre,
                        BookStatus.APPROVED,
                        currentBookId
                );

        List<BookRecord> yearBooks =
                repository.findTop10ByPublicationYearAndStatusAndBookIdNot(
                        year,
                        BookStatus.APPROVED,
                        currentBookId
                );

        List<BookRecord> randomBooks =
                repository.findTop10ByStatusAndBookIdNot(
                        BookStatus.APPROVED,
                        currentBookId
                );

        List<BookRecord> result = new ArrayList<>();

        int i = 0;

        // 2️⃣ Round Robin rotation
        while (result.size() < 6 &&
              (i < genreBooks.size() ||
               i < yearBooks.size() ||
               i < randomBooks.size())) {

            if (i < genreBooks.size()) {
                addIfNotExists(result, genreBooks.get(i));
            }

            if (i < yearBooks.size()) {
                addIfNotExists(result, yearBooks.get(i));
            }

            if (i < randomBooks.size()) {
                addIfNotExists(result, randomBooks.get(i));
            }

            i++;
        }

        return result.stream()
                .limit(6)
                .toList();
    }
    private void addIfNotExists(
            List<BookRecord> result,
            BookRecord book
    ) {
        if (!result.contains(book)) {
            result.add(book);
        }
    }


}
