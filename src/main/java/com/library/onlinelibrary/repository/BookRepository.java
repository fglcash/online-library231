package com.library.onlinelibrary.repository;

import com.library.onlinelibrary.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    Optional<Book> findByIsbn(String isbn);

    boolean existsByIsbn(String isbn);

    Page<Book> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    Page<Book> findAll(Pageable pageable);

    Page<Book> findByAvailableTrue(Pageable pageable);

    Page<Book> findByAuthorId(Long authorId, Pageable pageable);

    Page<Book> findByGenreId(Long genreId, Pageable pageable);

    @Query("SELECT b FROM Book b JOIN b.author a WHERE LOWER(a.name) LIKE LOWER(CONCAT('%', :authorName, '%'))")
    Page<Book> findByAuthorNameContaining(@Param("authorName") String authorName, Pageable pageable);

    @Query("SELECT b FROM Book b JOIN b.genre g WHERE LOWER(g.name) LIKE LOWER(CONCAT('%', :genreName, '%'))")
    Page<Book> findByGenreNameContaining(@Param("genreName") String genreName, Pageable pageable);

    Page<Book> findByPublicationYear(Integer publicationYear, Pageable pageable);

    @Query("SELECT b FROM Book b WHERE " +
            "LOWER(b.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(b.isbn) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(b.publisher) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<Book> searchBooks(@Param("query") String query, Pageable pageable);

    @Query("SELECT b FROM Book b WHERE " +
            "LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(b.author.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(b.genre.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Book> universalSearch(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT b FROM Book b WHERE " +
            "(:authorId IS NULL OR b.author.id = :authorId) AND " +
            "(:genreId IS NULL OR b.genre.id = :genreId) AND " +
            "(:available IS NULL OR b.available = :available)")
    Page<Book> findByCriteria(@Param("authorId") Long authorId,
                              @Param("genreId") Long genreId,
                              @Param("available") Boolean available,
                              Pageable pageable);

    @Query("SELECT b FROM Book b WHERE b.author.id = :authorId OR b.genre.id = :genreId")
    Page<Book> findByAuthorOrGenre(@Param("authorId") Long authorId,
                                   @Param("genreId") Long genreId,
                                   Pageable pageable);

    @Query("SELECT b FROM Book b WHERE b.id != :excludeId AND (b.author.id = :authorId OR b.genre.id = :genreId)")
    List<Book> findSimilarBooks(@Param("authorId") Long authorId,
                                @Param("genreId") Long genreId,
                                @Param("excludeId") Long excludeId);

    @Query("SELECT b FROM Book b ORDER BY b.createdAt DESC")
    Page<Book> findNewestBooks(Pageable pageable);

    @Query("SELECT b FROM Book b WHERE b.publicationYear >= :startYear AND b.publicationYear <= :endYear")
    Page<Book> findByPublicationYearRange(@Param("startYear") Integer startYear,
                                          @Param("endYear") Integer endYear,
                                          Pageable pageable);

    long countByAvailable(boolean available);

    @Query("SELECT COUNT(b) FROM Book b WHERE b.author.id = :authorId")
    long countByAuthorId(@Param("authorId") Long authorId);

    @Query("SELECT COUNT(b) FROM Book b WHERE b.genre.id = :genreId")
    long countByGenreId(@Param("genreId") Long genreId);
}