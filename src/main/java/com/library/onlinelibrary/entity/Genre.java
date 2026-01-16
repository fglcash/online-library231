package com.library.onlinelibrary.entity;

import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "genres")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Genre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @OneToMany(
            mappedBy = "genre",
            cascade = CascadeType.ALL,
            fetch = FetchType.LAZY,
            orphanRemoval = true
    )
    @JsonIgnore
    @Builder.Default
    private List<Book> books = new ArrayList<>();

    // Методы предметной области
    public void addBook(Book book) {
        if (book != null && !books.contains(book)) {
            books.add(book);
            book.setGenre(this);
        }
    }

    public void removeBook(Book book) {
        if (book != null && books.contains(book)) {
            books.remove(book);
            book.setGenre(null);
        }
    }

    public int getBooksCount() {
        return books.size();
    }

    public String getDescriptionSummary() {
        if (description == null || description.trim().isEmpty()) {
            return "Описание отсутствует";
        }
        String trimmed = description.trim();
        return trimmed.length() > 100 ?
                trimmed.substring(0, 100) + "..." : trimmed;
    }

    @Override
    public String toString() {
        return name;
    }
}