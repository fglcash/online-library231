package com.library.onlinelibrary.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "genres")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Genre {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @OneToMany(mappedBy = "genre", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Book> books = new ArrayList<>();

    // Конструктор для удобства
    public Genre(String name, String description) {
        this.name = name;
        this.description = description;
    }

    // Удобный метод для добавления книги
    public void addBook(Book book) {
        books.add(book);
        book.setGenre(this);
    }

    // Метод для отображения в выпадающих списках
    @Override
    public String toString() {
        return name;
    }
}