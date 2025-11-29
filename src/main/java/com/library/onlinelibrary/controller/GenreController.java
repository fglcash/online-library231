package com.library.onlinelibrary.controller;

import com.library.onlinelibrary.entity.Genre;
import com.library.onlinelibrary.repository.GenreRepository;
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
@RequestMapping("/genres")
public class GenreController {

    private final GenreRepository genreRepository;

    public GenreController(GenreRepository genreRepository) {
        this.genreRepository = genreRepository;
    }

    @GetMapping
    public String listGenres(@RequestParam(value = "page", defaultValue = "0") int page,
                             @RequestParam(value = "size", defaultValue = "10") int size,
                             Model model) {

        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Genre> genresPage = genreRepository.findAll(pageable);

            System.out.println("Found genres: " + genresPage.getTotalElements());
            System.out.println("Content size: " + genresPage.getContent().size());

            model.addAttribute("genresPage", genresPage);
            model.addAttribute("currentPage", page);

        } catch (Exception e) {
            System.out.println("Error loading genres: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", "Ошибка загрузки данных: " + e.getMessage());
        }

        return "genres/list";
    }

    @GetMapping("/{id}")
    public String genreDetails(@PathVariable Long id, Model model) {
        try {
            Optional<Genre> genreOptional = genreRepository.findById(id);

            if (genreOptional.isEmpty()) {
                model.addAttribute("error", "Жанр не найден");
                return "genres/list";
            }

            Genre genre = genreOptional.get();
            model.addAttribute("genre", genre);

        } catch (Exception e) {
            model.addAttribute("error", "Ошибка загрузки жанра: " + e.getMessage());
        }

        return "genres/details";
    }

    @GetMapping("/popular")
    public String popularGenres(Model model) {
        try {
            List<Genre> popularGenres = genreRepository.findPopularGenres();
            model.addAttribute("genres", popularGenres);
            model.addAttribute("title", "Популярные жанры");
        } catch (Exception e) {
            model.addAttribute("error", "Ошибка загрузки популярных жанров: " + e.getMessage());
        }

        return "genres/popular";
    }
}
