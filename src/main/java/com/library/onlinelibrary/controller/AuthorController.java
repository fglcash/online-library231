package com.library.onlinelibrary.controller;

import com.library.onlinelibrary.entity.Author;
import com.library.onlinelibrary.repository.AuthorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/authors")
public class AuthorController {

    @Autowired
    private AuthorRepository authorRepository;

    // Список всех авторов
    @GetMapping
    public String listAuthors(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String country,
            Model model) {

        List<Author> authors;

        if (search != null && !search.isEmpty()) {
            authors = authorRepository.findByNameContainingIgnoreCase(search);
            model.addAttribute("search", search);
        } else if (country != null && !country.isEmpty()) {
            authors = authorRepository.findByCountryContainingIgnoreCase(country);
            model.addAttribute("countryFilter", country);
        } else {
            authors = authorRepository.findAll();
        }

        // Авторы с книгами для отображения
        List<Author> authorsWithBooks = authorRepository.findAuthorsWithBooks();

        model.addAttribute("authors", authors);
        model.addAttribute("authorsWithBooks", authorsWithBooks);

        return "authors/list";
    }

    // Детальная страница автора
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

    // Популярные авторы
    @GetMapping("/popular")
    public String popularAuthors(Model model) {
        List<Author> popularAuthors = authorRepository.findPopularAuthors();
        model.addAttribute("authors", popularAuthors);
        model.addAttribute("title", "Популярные авторы");
        return "authors/list";
    }

    // Авторы по стране
    @GetMapping("/country/{country}")
    public String authorsByCountry(@PathVariable String country, Model model) {
        List<Author> authors = authorRepository.findByCountryContainingIgnoreCase(country);
        model.addAttribute("authors", authors);
        model.addAttribute("country", country);
        return "authors/by-country";
    }
}