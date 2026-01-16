package com.library.onlinelibrary.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "books")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "publication_year")
    private Integer publicationYear;

    @Column(unique = true, length = 20)
    private String isbn;

    @Column(length = 100)
    private String publisher;

    private Integer pages;

    @Column(length = 30)
    @Builder.Default
    private String language = "Русский";

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private Author author;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "genre_id", nullable = false)
    private Genre genre;

    @Column(name = "cover_image_url")
    private String coverImageUrl;

    @Builder.Default
    private boolean available = true;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Методы предметной области
    public String getCoverImagePath() {
        if (coverImageUrl != null && !coverImageUrl.trim().isEmpty()) {
            return coverImageUrl;
        }
        return "/images/covers/default-cover.jpg";
    }

    public String getShortDescription(int maxLength) {
        if (description == null || description.trim().isEmpty()) {
            return "";
        }
        String trimmed = description.trim();
        return trimmed.length() > maxLength ?
                trimmed.substring(0, maxLength) + "..." : trimmed;
    }

    public String getDefaultShortDescription() {
        return getShortDescription(150);
    }

    public boolean isRecent() {
        return createdAt != null &&
                createdAt.isAfter(LocalDateTime.now().minusMonths(6));
    }

    public void updateAvailability(boolean isAvailable) {
        this.available = isAvailable;
    }
}