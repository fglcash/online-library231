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

    // Пагинация для поиска
    @Query("SELECT b FROM Book b WHERE " +
            "LOWER(b.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(b.author.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(b.genre.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<Book> searchBooks(@Param("query") String query, Pageable pageable);

    // Пагинация для фильтров
    Page<Book> findByAuthorNameContainingIgnoreCase(String authorName, Pageable pageable);
    Page<Book> findByGenreNameContainingIgnoreCase(String genreName, Pageable pageable);
    Page<Book> findByPublicationYear(Integer year, Pageable pageable);

    // Метод для похожих книг
    @Query("SELECT b FROM Book b WHERE " +
            "(b.author.id = :authorId OR b.genre.id = :genreId) AND b.id != :excludeId")
    List<Book> findByAuthorIdOrGenreId(@Param("authorId") Long authorId,
                                       @Param("genreId") Long genreId,
                                       @Param("excludeId") Long excludeId);
}

