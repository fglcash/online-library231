package com.library.onlinelibrary.controller;

import com.library.onlinelibrary.entity.Book;
import com.library.onlinelibrary.entity.Author;
import com.library.onlinelibrary.entity.Genre;
import com.library.onlinelibrary.repository.BookRepository;
import com.library.onlinelibrary.repository.AuthorRepository;
import com.library.onlinelibrary.repository.GenreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/books")
public class BookController {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private GenreRepository genreRepository;

    // Список всех книг с пагинацией
    @GetMapping
    public String listBooks(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) Integer year,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("title").ascending());
        Page<Book> booksPage;

        if (search != null && !search.isEmpty()) {
            // Поиск по всем полям
            booksPage = bookRepository.searchBooks(search, pageable);
            model.addAttribute("search", search);
        } else if (author != null && !author.isEmpty()) {
            // Фильтр по автору
            booksPage = bookRepository.findByAuthorNameContainingIgnoreCase(author, pageable);
            model.addAttribute("authorFilter", author);
        } else if (genre != null && !genre.isEmpty()) {
            // Фильтр по жанру
            booksPage = bookRepository.findByGenreNameContainingIgnoreCase(genre, pageable);
            model.addAttribute("genreFilter", genre);
        } else if (year != null) {
            // Фильтр по году
            booksPage = bookRepository.findByPublicationYear(year, pageable);
            model.addAttribute("yearFilter", year);
        } else {
            // Все книги
            booksPage = bookRepository.findAll(pageable);
        }

        // Данные для фильтров
        List<Author> authors = authorRepository.findAll();
        List<Genre> genres = genreRepository.findAll();

        model.addAttribute("books", booksPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", booksPage.getTotalPages());
        model.addAttribute("totalItems", booksPage.getTotalElements());
        model.addAttribute("authors", authors);
        model.addAttribute("genres", genres);

        return "books/list";
    }

    // Детальная страница книги
    @GetMapping("/{id}")
    public String bookDetails(@PathVariable Long id, Model model) {
        Optional<Book> bookOptional = bookRepository.findById(id);

        if (bookOptional.isEmpty()) {
            model.addAttribute("error", "Книга не найдена");
            return "error/404";
        }

        Book book = bookOptional.get();

        // Похожие книги (того же автора или жанра)
        List<Book> similarBooks = bookRepository.findByAuthorIdOrGenreId(
                book.getAuthor().getId(), book.getGenre().getId(), id);

        model.addAttribute("book", book);
        model.addAttribute("similarBooks", similarBooks);

        return "books/details";
    }

    // Быстрый поиск книг
    @GetMapping("/search")
    public String quickSearch(@RequestParam String query, Model model) {
        List<Book> books = bookRepository.searchBooks(query);
        model.addAttribute("books", books);
        model.addAttribute("searchQuery", query);
        model.addAttribute("resultsCount", books.size());
        return "books/search-results";
    }

    // Книги по автору
    @GetMapping("/author/{authorId}")
    public String booksByAuthor(@PathVariable Long authorId, Model model) {
        Optional<Author> authorOptional = authorRepository.findById(authorId);

        if (authorOptional.isEmpty()) {
            model.addAttribute("error", "Автор не найден");
            return "error/404";
        }

        Author author = authorOptional.get();
        List<Book> books = bookRepository.findByAuthorId(authorId);

        model.addAttribute("author", author);
        model.addAttribute("books", books);

        return "books/by-author";
    }

    // Книги по жанру
    @GetMapping("/genre/{genreId}")
    public String booksByGenre(@PathVariable Long genreId, Model model) {
        Optional<Genre> genreOptional = genreRepository.findById(genreId);

        if (genreOptional.isEmpty()) {
            model.addAttribute("error", "Жанр не найден");
            return "error/404";
        }

        Genre genre = genreOptional.get();
        List<Book> books = bookRepository.findByGenreId(genreId);

        model.addAttribute("genre", genre);
        model.addAttribute("books", books);

        return "books/by-genre";
    }
}