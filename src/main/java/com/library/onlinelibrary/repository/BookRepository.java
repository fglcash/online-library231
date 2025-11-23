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

    // Базовые методы поиска (без пагинации)
    List<Book> findByTitleContainingIgnoreCase(String title);

    @Query("SELECT b FROM Book b JOIN b.author a WHERE LOWER(a.name) LIKE LOWER(CONCAT('%', :authorName, '%'))")
    List<Book> findByAuthorNameContainingIgnoreCase(@Param("authorName") String authorName);

    @Query("SELECT b FROM Book b JOIN b.genre g WHERE LOWER(g.name) LIKE LOWER(CONCAT('%', :genreName, '%'))")
    List<Book> findByGenreNameContainingIgnoreCase(@Param("genreName") String genreName);

    List<Book> findByAvailableTrue();
    List<Book> findByAuthorId(Long authorId);
    List<Book> findByGenreId(Long genreId);
    Optional<Book> findByIsbn(String isbn);

    // Исправленный метод - только один параметр
    List<Book> findByPublicationYear(Integer year);

    List<Book> findTop5ByOrderByCreatedAtDesc();
    boolean existsByIsbn(String isbn);
    long countByAvailable(boolean available);

    // Методы с пагинацией (только Pageable параметр)
    Page<Book> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    @Query("SELECT b FROM Book b JOIN b.author a WHERE LOWER(a.name) LIKE LOWER(CONCAT('%', :authorName, '%'))")
    Page<Book> findByAuthorNameContainingIgnoreCase(@Param("authorName") String authorName, Pageable pageable);

    @Query("SELECT b FROM Book b JOIN b.genre g WHERE LOWER(g.name) LIKE LOWER(CONCAT('%', :genreName, '%'))")
    Page<Book> findByGenreNameContainingIgnoreCase(@Param("genreName") String genreName, Pageable pageable);

    Page<Book> findByAuthorId(Long authorId, Pageable pageable);
    Page<Book> findByGenreId(Long genreId, Pageable pageable);
    Page<Book> findByAvailableTrue(Pageable pageable);
    Page<Book> findAll(Pageable pageable);

    // Универсальный поиск
    @Query("SELECT b FROM Book b WHERE " +
            "LOWER(b.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(b.author.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(b.genre.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<Book> searchBooks(@Param("query") String query, Pageable pageable);

    // Похожие книги (исключая текущую книгу)
    @Query("SELECT b FROM Book b WHERE (b.author.id = :authorId OR b.genre.id = :genreId) AND b.id != :excludeId")
    List<Book> findByAuthorIdOrGenreId(@Param("authorId") Long authorId,
                                       @Param("genreId") Long genreId,
                                       @Param("excludeId") Long excludeId);

    // Добавьте метод для поиска по году с пагинацией
    @Query("SELECT b FROM Book b WHERE b.publicationYear = :year")
    Page<Book> findByPublicationYearWithPagination(@Param("year") Integer year, Pageable pageable);
}