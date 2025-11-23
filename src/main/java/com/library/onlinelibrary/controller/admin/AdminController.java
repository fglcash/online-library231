package com.library.onlinelibrary.controller.admin;

import com.library.onlinelibrary.repository.BookRepository;
import com.library.onlinelibrary.repository.UserRepository;
import com.library.onlinelibrary.repository.AuthorRepository;
import com.library.onlinelibrary.repository.GenreRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final AuthorRepository authorRepository;
    private final GenreRepository genreRepository;

    public AdminController(BookRepository bookRepository,
                           UserRepository userRepository,
                           AuthorRepository authorRepository,
                           GenreRepository genreRepository) {
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.authorRepository = authorRepository;
        this.genreRepository = genreRepository;
    }

    @GetMapping
    public String adminDashboard(Model model) {
        // Статистика для дашборда
        long totalBooks = bookRepository.count();
        long totalUsers = userRepository.count();
        long totalAuthors = authorRepository.count();
        long totalGenres = genreRepository.count();
        long availableBooks = bookRepository.countByAvailable(true);

        model.addAttribute("totalBooks", totalBooks);
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("totalAuthors", totalAuthors);
        model.addAttribute("totalGenres", totalGenres);
        model.addAttribute("availableBooks", availableBooks);

        // Последние добавленные книги
        var recentBooks = bookRepository.findTop5ByOrderByCreatedAtDesc();
        model.addAttribute("recentBooks", recentBooks);

        return "admin/index";
    }
}