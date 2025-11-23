package com.library.onlinelibrary.controller;

import com.library.onlinelibrary.entity.Author;
import com.library.onlinelibrary.repository.AuthorRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/authors")
public class AuthorController {

    private final AuthorRepository authorRepository;

    public AuthorController(AuthorRepository authorRepository) {
        this.authorRepository = authorRepository;
    }

    @GetMapping
    public String listAuthors(@RequestParam(value = "page", defaultValue = "0") int page,
                              @RequestParam(value = "size", defaultValue = "20") int size,
                              Model model) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Author> authorsPage = authorRepository.findAll(pageable);

        model.addAttribute("authorsPage", authorsPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", authorsPage.getTotalPages());

        return "authors/list";
    }

    @GetMapping("/{id}")
    public String authorDetails(@PathVariable Long id, Model model) {
        Optional<Author> authorOptional = authorRepository.findById(id);

        if (authorOptional.isEmpty()) {
            model.addAttribute("error", "Автор не найден");
            return "error/404";
        }

        Author author = authorOptional.get();

        model.addAttribute("author", author);

        return "authors/details";
    }

    @GetMapping("/popular")
    public String popularAuthors(Model model) {
        List<Author> popularAuthors = authorRepository.findPopularAuthors();

        model.addAttribute("authors", popularAuthors);
        model.addAttribute("title", "Популярные авторы");

        return "authors/popular";
    }

    @GetMapping("/search")
    public String searchAuthors(@RequestParam(value = "q", required = false) String query,
                                @RequestParam(value = "page", defaultValue = "0") int page,
                                @RequestParam(value = "size", defaultValue = "20") int size,
                                Model model) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Author> authorsPage;

        if (query != null && !query.trim().isEmpty()) {
            authorsPage = authorRepository.findByNameContainingIgnoreCase(query, pageable);
            model.addAttribute("query", query);
        } else {
            authorsPage = authorRepository.findAll(pageable);
        }

        model.addAttribute("authorsPage", authorsPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", authorsPage.getTotalPages());

        return "authors/search";
    }
}