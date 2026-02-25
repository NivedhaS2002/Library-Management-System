package com.example.library.repository;

import com.example.library.domain.BookRecord;
import com.example.library.domain.BookStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookStoreRepository extends JpaRepository<BookRecord, Long> {
	List<BookRecord> findByStatus(BookStatus status);

	List<BookRecord> findByAuthorContainingIgnoreCaseAndStatus(
	        String author, BookStatus status);

	List<BookRecord> findByGenreContainingIgnoreCaseAndStatus(
	        String genre, BookStatus status);

	List<BookRecord> findByAuthorContainingIgnoreCaseAndGenreContainingIgnoreCaseAndStatus(
	        String author, String genre, BookStatus status);

    List<BookRecord> findByAuthorContainingIgnoreCase(String author);

    List<BookRecord> findByGenreContainingIgnoreCase(String genre);

    List<BookRecord> findByAuthorContainingIgnoreCaseAndGenreContainingIgnoreCase(
            String author, String genre
    );
   
    Page<BookRecord> findByStatus(
            BookStatus status,
            Pageable pageable
    );

    Page<BookRecord> findByAuthorAndStatus(
            String author,
            BookStatus status,
            Pageable pageable
    );
    Page<BookRecord> findByAuthor(String author, Pageable pageable);
    List<BookRecord> findTop5ByGenreAndBookIdNotAndStatus(
            String genre,
            Long bookId,
            BookStatus status
    );
    Page<BookRecord> findByGenreAndPublicationYearAndStatusAndBookIdNot(
            String genre,
            Integer publicationYear,
            BookStatus status,
            Long bookId,
            Pageable pageable
    );
    Page<BookRecord> 
    findByStatusAndBookIdNotAndGenreIgnoreCaseOrStatusAndBookIdNotAndPublicationYear(
            BookStatus status1,
            Long bookId1,
            String genre,
            BookStatus status2,
            Long bookId2,
            Integer publicationYear,
            Pageable pageable
    );
    List<BookRecord> findTop10ByGenreAndStatusAndBookIdNot(
            String genre,
            BookStatus status,
            Long bookId
    );

    List<BookRecord> findTop10ByPublicationYearAndStatusAndBookIdNot(
            Integer publicationYear,
            BookStatus status,
            Long bookId
    );

    List<BookRecord> findTop10ByStatusAndBookIdNot(
            BookStatus status,
            Long bookId
    );


}
