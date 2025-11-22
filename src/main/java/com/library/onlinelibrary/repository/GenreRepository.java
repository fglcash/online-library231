package com.library.onlinelibrary.repository;

import com.library.onlinelibrary.entity.Genre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface GenreRepository extends JpaRepository<Genre, Long> {

    // Поиск по точному названию
    Optional<Genre> findByName(String name);

    // Поиск по названию (без учета регистра)
    List<Genre> findByNameContainingIgnoreCase(String name);

    // Проверка существования жанра
    boolean existsByName(String name);

    // Популярные жанры (с наибольшим количеством книг)
    @Query("SELECT g FROM Genre g ORDER BY SIZE(g.books) DESC")
    List<Genre> findPopularGenres();

    // Жанры с книгами
    @Query("SELECT g FROM Genre g WHERE SIZE(g.books) > 0")
    List<Genre> findGenresWithBooks();

    // Поиск по описанию
    List<Genre> findByDescriptionContainingIgnoreCase(String description);
}