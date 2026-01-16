package com.library.onlinelibrary.entity;

import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "authors")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Author {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String biography;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(length = 50)
    private String country;

    @Column(name = "created_at", updatable = false)
    private LocalDate createdAt;

    @OneToMany(
            mappedBy = "author",
            cascade = CascadeType.ALL,
            fetch = FetchType.LAZY,
            orphanRemoval = true
    )
    @JsonIgnore
    @Builder.Default
    private List<Book> books = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDate.now();
        }
    }

    // Методы предметной области
    public void addBook(Book book) {
        if (book != null && !books.contains(book)) {
            books.add(book);
            book.setAuthor(this);
        }
    }

    public void removeBook(Book book) {
        if (book != null && books.contains(book)) {
            books.remove(book);
            book.setAuthor(null);
        }
    }

    public String getFormattedBirthDate() {
        return birthDate != null ? birthDate.toString() : "Не указано";
    }

    public int getBooksCount() {
        return books.size();
    }
}