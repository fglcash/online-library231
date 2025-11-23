package com.library.onlinelibrary.controller;

import com.library.onlinelibrary.entity.Genre;
import com.library.onlinelibrary.repository.GenreRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/genres")
public class GenreController {

    private final GenreRepository genreRepository;

    public GenreController(GenreRepository genreRepository) {
        this.genreRepository = genreRepository;
    }

    @GetMapping
    public String listGenres(Model model) {
        List<Genre> genres = genreRepository.findAll();

        model.addAttribute("genres", genres);

        return "genres/list";
    }

    @GetMapping("/{id}")
    public String genreDetails(@PathVariable Long id, Model model) {
        Optional<Genre> genreOptional = genreRepository.findById(id);

        if (genreOptional.isEmpty()) {
            model.addAttribute("error", "Жанр не найден");
            return "error/404";
        }

        Genre genre = genreOptional.get();

        model.addAttribute("genre", genre);

        return "genres/details";
    }

    @GetMapping("/popular")
    public String popularGenres(Model model) {
        List<Genre> popularGenres = genreRepository.findPopularGenres();

        model.addAttribute("genres", popularGenres);
        model.addAttribute("title", "Популярные жанры");

        return "genres/popular";
    }
}