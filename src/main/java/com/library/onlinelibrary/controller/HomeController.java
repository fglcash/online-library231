package com.library.onlinelibrary.controller;

import com.library.onlinelibrary.entity.Book;
import com.library.onlinelibrary.repository.BookRepository;
import com.library.onlinelibrary.repository.AuthorRepository;
import com.library.onlinelibrary.repository.GenreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;

@Controller
public class HomeController {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private GenreRepository genreRepository;

    @GetMapping("/")
    public String home(Model model) {
        // Последние добавленные книги
        List<Book> recentBooks = bookRepository.findTop5ByOrderByCreatedAtDesc();

        // Доступные книги
        List<Book> availableBooks = bookRepository.findByAvailableTrue();

        // Статистика для главной страницы
        long totalBooks = bookRepository.count();
        long availableBooksCount = bookRepository.countByAvailable(true);
        long totalAuthors = authorRepository.count();
        long totalGenres = genreRepository.count();

        model.addAttribute("recentBooks", recentBooks);
        model.addAttribute("availableBooks", availableBooks);
        model.addAttribute("totalBooks", totalBooks);
        model.addAttribute("availableBooksCount", availableBooksCount);
        model.addAttribute("totalAuthors", totalAuthors);
        model.addAttribute("totalGenres", totalGenres);

        return "index";
    }

    @GetMapping("/about")
    public String about() {
        return "about";
    }

    @GetMapping("/contact")
    public String contact() {
        return "contact";
    }
}