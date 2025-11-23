package com.library.onlinelibrary.repository;

import com.library.onlinelibrary.entity.Author;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Repository
public interface AuthorRepository extends JpaRepository<Author, Long> {

    // Поиск по имени (без учета регистра)
    List<Author> findByNameContainingIgnoreCase(String name);

    // Поиск точного совпадения имени
    Optional<Author> findByName(String name);

    // Проверка существования автора
    boolean existsByName(String name);

    // Авторы из определенной страны
    List<Author> findByCountryContainingIgnoreCase(String country);

    // Авторы с книгами
    @Query("SELECT a FROM Author a WHERE SIZE(a.books) > 0")
    List<Author> findAuthorsWithBooks();

    // Популярные авторы (с наибольшим количеством книг)
    @Query("SELECT a FROM Author a ORDER BY SIZE(a.books) DESC")
    List<Author> findPopularAuthors();

    // Поиск авторов по начальной букве имени
    @Query("SELECT a FROM Author a WHERE LOWER(a.name) LIKE LOWER(CONCAT(:letter, '%'))")
    List<Author> findByNameStartingWithIgnoreCase(String letter);

    Page<Author> findByNameContainingIgnoreCase(String name, Pageable pageable);
    Page<Author> findByCountryContainingIgnoreCase(String country, Pageable pageable);

}