package com.library.onlinelibrary.repository;

import com.library.onlinelibrary.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    // Поиск по названию (без учета регистра)
    List<Book> findByTitleContainingIgnoreCase(String title);

    // Поиск по автору (через связь)
    @Query("SELECT b FROM Book b JOIN b.author a WHERE LOWER(a.name) LIKE LOWER(CONCAT('%', :authorName, '%'))")
    List<Book> findByAuthorNameContainingIgnoreCase(@Param("authorName") String authorName);

    // Поиск по жанру
    @Query("SELECT b FROM Book b JOIN b.genre g WHERE LOWER(g.name) LIKE LOWER(CONCAT('%', :genreName, '%'))")
    List<Book> findByGenreNameContainingIgnoreCase(@Param("genreName") String genreName);

    // Доступные книги
    List<Book> findByAvailableTrue();

    // Поиск по ISBN
    Optional<Book> findByIsbn(String isbn);

    // Поиск по году публикации
    List<Book> findByPublicationYear(Integer year);

    // Книги определенного автора
    List<Book> findByAuthorId(Long authorId);

    // Книги определенного жанра
    List<Book> findByGenreId(Long genreId);

    // Последние добавленные книги
    List<Book> findTop5ByOrderByCreatedAtDesc();

    // Поиск по нескольким полям
    @Query("SELECT b FROM Book b WHERE " +
            "LOWER(b.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(b.author.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(b.genre.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Book> searchBooks(@Param("query") String query);

    // Проверка существования по ISBN
    boolean existsByIsbn(String isbn);

    // Количество книг по доступности
    long countByAvailable(boolean available);

    // Добавим методы:
    Page<Book> findByTitleContainingIgnoreCase(String title, Pageable pageable);
    Page<Book> findByAuthorNameContainingIgnoreCase(String authorName, Pageable pageable);
    Page<Book> findByGenreNameContainingIgnoreCase(String genreName, Pageable pageable);
    Page<Book> findByAuthorId(Long authorId, Pageable pageable);
    Page<Book> findByGenreId(Long genreId, Pageable pageable);
    Page<Book> findByAvailableTrue(Pageable pageable);

    @Query("SELECT b FROM Book b WHERE " +
            "LOWER(b.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(b.author.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(b.genre.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<Book> searchBooks(@Param("query") String query, Pageable pageable);

    @Query("SELECT b FROM Book b WHERE b.author.id = :authorId OR b.genre.id = :genreId AND b.id != :excludeId")
    List<Book> findByAuthorIdOrGenreId(@Param("authorId") Long authorId,
                                       @Param("genreId") Long genreId,
                                       @Param("excludeId") Long excludeId);

    @Query("SELECT b FROM Book b WHERE LOWER(b.title) LIKE LOWER(CONCAT('%', :title, '%')) OR " +
            "LOWER(b.author.name) LIKE LOWER(CONCAT('%', :authorName, '%')) OR " +
            "LOWER(b.genre.name) LIKE LOWER(CONCAT('%', :genreName, '%'))")
    Page<Book> findByTitleContainingIgnoreCaseOrAuthorNameContainingIgnoreCaseOrGenreNameContainingIgnoreCase(
            @Param("title") String title,
            @Param("authorName") String authorName,
            @Param("genreName") String genreName,
            Pageable pageable);

}
