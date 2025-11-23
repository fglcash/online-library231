package com.library.onlinelibrary.controller.admin;

import com.library.onlinelibrary.entity.Genre;
import com.library.onlinelibrary.repository.GenreRepository;
import com.library.onlinelibrary.repository.BookRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/admin/genres")
public class AdminGenreController {

    private final GenreRepository genreRepository;
    private final BookRepository bookRepository;

    public AdminGenreController(GenreRepository genreRepository, BookRepository bookRepository) {
        this.genreRepository = genreRepository;
        this.bookRepository = bookRepository;
    }

    @GetMapping
    public String listGenres(@RequestParam(value = "page", defaultValue = "0") int page,
                             @RequestParam(value = "size", defaultValue = "10") int size,
                             Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("name"));
        Page<Genre> genresPage = genreRepository.findAll(pageable);

        model.addAttribute("genresPage", genresPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", genresPage.getTotalPages());

        return "admin/genres/list";
    }

    @GetMapping("/new")
    public String showGenreForm(Model model) {
        model.addAttribute("genre", new Genre());
        model.addAttribute("isEdit", false);
        return "admin/genres/form";
    }

    @PostMapping
    public String saveGenre(@ModelAttribute Genre genre, RedirectAttributes redirectAttributes) {
        try {
            // Проверяем уникальность названия жанра
            if (genreRepository.existsByName(genre.getName())) {
                redirectAttributes.addFlashAttribute("error", "Жанр с таким названием уже существует");
                return "redirect:/admin/genres/new";
            }

            genreRepository.save(genre);
            redirectAttributes.addFlashAttribute("success", "Жанр успешно сохранен!");
            return "redirect:/admin/genres";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при сохранении жанра: " + e.getMessage());
            return "redirect:/admin/genres/new";
        }
    }

    @GetMapping("/{id}/edit")
    public String editGenre(@PathVariable Long id, Model model) {
        Optional<Genre> genreOptional = genreRepository.findById(id);
        if (genreOptional.isEmpty()) {
            model.addAttribute("error", "Жанр не найден");
            return "redirect:/admin/genres";
        }

        model.addAttribute("genre", genreOptional.get());
        model.addAttribute("isEdit", true);
        return "admin/genres/form";
    }

    @GetMapping("/{id}/delete")
    public String deleteGenre(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            // Проверяем, есть ли книги в этом жанре
            long bookCount = bookRepository.findByGenreId(id).size();
            if (bookCount > 0) {
                redirectAttributes.addFlashAttribute("error",
                        "Нельзя удалить жанр, в котором есть книги. Сначала удалите или переместите книги.");
                return "redirect:/admin/genres";
            }

            genreRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Жанр успешно удален!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при удалении жанра: " + e.getMessage());
        }
        return "redirect:/admin/genres";
    }

    @GetMapping("/{id}")
    public String genreDetails(@PathVariable Long id, Model model) {
        Optional<Genre> genreOptional = genreRepository.findById(id);
        if (genreOptional.isEmpty()) {
            model.addAttribute("error", "Жанр не найден");
            return "redirect:/admin/genres";
        }

        Genre genre = genreOptional.get();
        var genreBooks = bookRepository.findByGenreId(id);

        model.addAttribute("genre", genre);
        model.addAttribute("books", genreBooks);

        return "admin/genres/details";
    }
}