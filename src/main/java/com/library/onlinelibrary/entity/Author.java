package com.library.onlinelibrary.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "authors")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Author {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String biography;

    private LocalDate birthDate;

    private String country;

    @Column(updatable = false)
    private LocalDate createdAt = LocalDate.now();

    @OneToMany(mappedBy = "author", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Book> books = new ArrayList<>();

    // Конструктор для удобства создания
    public Author(String name, String biography, LocalDate birthDate, String country) {
        this.name = name;
        this.biography = biography;
        this.birthDate = birthDate;
        this.country = country;
    }

    // Удобный метод для добавления книги
    public void addBook(Book book) {
        books.add(book);
        book.setAuthor(this);
    }
}