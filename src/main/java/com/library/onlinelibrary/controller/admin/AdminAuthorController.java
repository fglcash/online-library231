package com.library.onlinelibrary.controller.admin;

import com.library.onlinelibrary.entity.Author;
import com.library.onlinelibrary.repository.AuthorRepository;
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
@RequestMapping("/admin/authors")
public class AdminAuthorController {

    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;

    public AdminAuthorController(AuthorRepository authorRepository, BookRepository bookRepository) {
        this.authorRepository = authorRepository;
        this.bookRepository = bookRepository;
    }

    @GetMapping
    public String listAuthors(@RequestParam(value = "page", defaultValue = "0") int page,
                              @RequestParam(value = "size", defaultValue = "10") int size,
                              Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("name"));
        Page<Author> authorsPage = authorRepository.findAll(pageable);

        model.addAttribute("authorsPage", authorsPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", authorsPage.getTotalPages());

        return "admin/authors/list";
    }

    @GetMapping("/new")
    public String showAuthorForm(Model model) {
        model.addAttribute("author", new Author());
        model.addAttribute("isEdit", false);
        return "admin/authors/form";
    }

    @PostMapping
    public String saveAuthor(@ModelAttribute Author author, RedirectAttributes redirectAttributes) {
        try {
            authorRepository.save(author);
            redirectAttributes.addFlashAttribute("success", "Автор успешно сохранен!");
            return "redirect:/admin/authors";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при сохранении автора: " + e.getMessage());
            return "redirect:/admin/authors/new";
        }
    }

    @GetMapping("/{id}/edit")
    public String editAuthor(@PathVariable Long id, Model model) {
        Optional<Author> authorOptional = authorRepository.findById(id);
        if (authorOptional.isEmpty()) {
            model.addAttribute("error", "Автор не найден");
            return "redirect:/admin/authors";
        }

        model.addAttribute("author", authorOptional.get());
        model.addAttribute("isEdit", true);
        return "admin/authors/form";
    }

    @GetMapping("/{id}/delete")
    public String deleteAuthor(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            // Проверяем, есть ли книги у этого автора
            long bookCount = bookRepository.findByAuthorId(id).size();
            if (bookCount > 0) {
                redirectAttributes.addFlashAttribute("error",
                        "Нельзя удалить автора, у которого есть книги. Сначала удалите или переместите книги.");
                return "redirect:/admin/authors";
            }

            authorRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Автор успешно удален!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при удалении автора: " + e.getMessage());
        }
        return "redirect:/admin/authors";
    }

    @GetMapping("/{id}")
    public String authorDetails(@PathVariable Long id, Model model) {
        Optional<Author> authorOptional = authorRepository.findById(id);
        if (authorOptional.isEmpty()) {
            model.addAttribute("error", "Автор не найден");
            return "redirect:/admin/authors";
        }

        Author author = authorOptional.get();
        var authorBooks = bookRepository.findByAuthorId(id);

        model.addAttribute("author", author);
        model.addAttribute("books", authorBooks);

        return "admin/authors/details";
    }
}