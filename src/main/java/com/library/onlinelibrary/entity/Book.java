package com.library.onlinelibrary.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "books")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "publication_year")
    private Integer publicationYear;

    @Column(unique = true)
    private String isbn;

    private String publisher;

    private Integer pages;

    private String language = "Русский";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private Author author;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "genre_id", nullable = false)
    private Genre genre;

    @Column(name = "cover_image")
    private String coverImage;

    private boolean available = true;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    // Конструктор для удобства
    public Book(String title, String description, Integer publicationYear,
                String isbn, Author author, Genre genre) {
        this.title = title;
        this.description = description;
        this.publicationYear = publicationYear;
        this.isbn = isbn;
        this.author = author;
        this.genre = genre;
    }

    // Геттер для отображения изображения по умолчанию
    public String getCoverImagePath() {
        if (coverImage != null && !coverImage.isEmpty()) {
            return coverImage;
        }
        return "/images/covers/default-cover.jpg";
    }

    // Геттер для краткого описания
    public String getShortDescription() {
        if (description == null) return "";
        return description.length() > 150 ?
                description.substring(0, 150) + "..." :
                description;
    }

    // PrePersist и PreUpdate методы
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}