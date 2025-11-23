package com.library.onlinelibrary.controller;

import com.library.onlinelibrary.entity.Book;
import com.library.onlinelibrary.repository.BookRepository;
import com.library.onlinelibrary.repository.GenreRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class HomeController {

    private final BookRepository bookRepository;
    private final GenreRepository genreRepository;

    public HomeController(BookRepository bookRepository, GenreRepository genreRepository) {
        this.bookRepository = bookRepository;
        this.genreRepository = genreRepository;
    }

    @GetMapping("/")
    public String home(Model model) {
        // Новые книги (последние добавленные)
        List<Book> newBooks = bookRepository.findTop5ByOrderByCreatedAtDesc();

        // Доступные книги
        List<Book> availableBooks = bookRepository.findByAvailableTrue();

        // Популярные жанры
        var popularGenres = genreRepository.findPopularGenres();

        model.addAttribute("newBooks", newBooks);
        model.addAttribute("availableBooks", availableBooks);
        model.addAttribute("popularGenres", popularGenres);
        model.addAttribute("totalBooks", bookRepository.count());
        model.addAttribute("availableBooksCount", bookRepository.countByAvailable(true));

        return "index";
    }

    @GetMapping("/search")
    public String searchBooks(@RequestParam(value = "query", required = false) String query,
                              @RequestParam(value = "page", defaultValue = "0") int page,
                              @RequestParam(value = "size", defaultValue = "12") int size,
                              Model model) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Book> booksPage;

        if (query != null && !query.trim().isEmpty()) {
            booksPage = bookRepository.findByTitleContainingIgnoreCaseOrAuthorNameContainingIgnoreCaseOrGenreNameContainingIgnoreCase(
                    query, query, query, pageable);
            model.addAttribute("query", query);
        } else {
            booksPage = bookRepository.findAll(pageable);
        }

        model.addAttribute("booksPage", booksPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", booksPage.getTotalPages());
        model.addAttribute("totalItems", booksPage.getTotalElements());

        return "books/search";
    }
}