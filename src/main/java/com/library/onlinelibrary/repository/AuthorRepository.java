package com.library.onlinelibrary.repository;

import com.library.onlinelibrary.entity.Author;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AuthorRepository extends JpaRepository<Author, Long> {

    Optional<Author> findByName(String name);

    boolean existsByName(String name);

    Page<Author> findByNameContainingIgnoreCase(String name, Pageable pageable);

    Page<Author> findAll(Pageable pageable);

    List<Author> findByCountryIgnoreCase(String country);

    List<Author> findByCountryContainingIgnoreCase(String country);

    @Query("SELECT a FROM Author a WHERE LOWER(a.name) LIKE LOWER(CONCAT(:letter, '%'))")
    List<Author> findByFirstLetter(@Param("letter") String letter);

    @Query("SELECT a FROM Author a WHERE SIZE(a.books) > 0")
    List<Author> findAuthorsWithBooks();

    @Query("SELECT a FROM Author a LEFT JOIN a.books b " +
            "GROUP BY a ORDER BY COUNT(b) DESC")
    Page<Author> findPopularAuthors(Pageable pageable);

    @Query("SELECT COUNT(b) FROM Author a JOIN a.books b WHERE a.id = :authorId")
    long countBooksByAuthorId(@Param("authorId") Long authorId);

    @Query("SELECT a FROM Author a WHERE a.birthDate BETWEEN :startDate AND :endDate")
    List<Author> findAuthorsByBirthDateRange(@Param("startDate") java.time.LocalDate startDate,
                                             @Param("endDate") java.time.LocalDate endDate);

    @Query("SELECT a FROM Author a WHERE a.createdAt >= :sinceDate")
    List<Author> findAuthorsCreatedAfter(@Param("sinceDate") java.time.LocalDate sinceDate);
}