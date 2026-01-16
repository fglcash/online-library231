package com.library.onlinelibrary.repository;

import com.library.onlinelibrary.entity.Genre;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GenreRepository extends JpaRepository<Genre, Long> {

    Optional<Genre> findByName(String name);

    boolean existsByName(String name);

    Page<Genre> findAll(Pageable pageable);

    Page<Genre> findByNameContainingIgnoreCase(String name, Pageable pageable);

    @Query("SELECT g FROM Genre g WHERE LOWER(g.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Genre> findByDescriptionContaining(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT g FROM Genre g LEFT JOIN g.books b " +
            "GROUP BY g ORDER BY COUNT(b) DESC")
    Page<Genre> findPopularGenres(Pageable pageable);

    @Query("SELECT g FROM Genre g WHERE SIZE(g.books) > 0")
    List<Genre> findGenresWithBooks();

    @Query("SELECT g FROM Genre g WHERE SIZE(g.books) > :minBooksCount")
    List<Genre> findGenresWithMinBooks(@Param("minBooksCount") int minBooksCount);

    @Query("SELECT COUNT(b) FROM Genre g JOIN g.books b WHERE g.id = :genreId")
    long countBooksByGenreId(@Param("genreId") Long genreId);
}