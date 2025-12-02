package com.library.onlinelibrary.controller.admin;

import com.library.onlinelibrary.entity.Book;
import com.library.onlinelibrary.repository.BookRepository;
import com.library.onlinelibrary.repository.AuthorRepository;
import com.library.onlinelibrary.repository.GenreRepository;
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
@RequestMapping("/admin/books")
public class AdminBookController {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final GenreRepository genreRepository;

    public AdminBookController(BookRepository bookRepository,
                               AuthorRepository authorRepository,
                               GenreRepository genreRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
        this.genreRepository = genreRepository;
    }

    @GetMapping
    public String listBooks(@RequestParam(value = "page", defaultValue = "0") int page,
                            @RequestParam(value = "size", defaultValue = "10") int size,
                            @RequestParam(value = "search", required = false) String search,
                            Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Book> booksPage;

        if (search != null && !search.trim().isEmpty()) {
            booksPage = bookRepository.searchBooks(search, pageable);
            model.addAttribute("search", search);
        } else {
            booksPage = bookRepository.findAll(pageable);
        }

        model.addAttribute("booksPage", booksPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", booksPage.getTotalPages());

        return "admin/books/list";
    }

    @GetMapping("/new")
    public String showBookForm(Model model) {
        model.addAttribute("book", new Book());
        model.addAttribute("authors", authorRepository.findAll());
        model.addAttribute("genres", genreRepository.findAll());
        model.addAttribute("isEdit", false);
        return "admin/books/form";
    }

    @PostMapping
    public String saveBook(@ModelAttribute Book book, RedirectAttributes redirectAttributes) {
        try {
            bookRepository.save(book);
            redirectAttributes.addFlashAttribute("success", "Книга успешно сохранена!");
            return "redirect:/admin/books";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при сохранении книги: " + e.getMessage());
            return "redirect:/admin/books/new";
        }
    }

    @GetMapping("/{id}/edit")
    public String editBook(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Book> bookOptional = bookRepository.findById(id);
        if (bookOptional.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Книга не найдена");
            return "redirect:/admin/books";
        }

        model.addAttribute("book", bookOptional.get());
        model.addAttribute("authors", authorRepository.findAll());
        model.addAttribute("genres", genreRepository.findAll());
        model.addAttribute("isEdit", true);
        return "admin/books/form";
    }

    @PostMapping("/{id}")
    public String updateBook(@PathVariable Long id,
                             @ModelAttribute Book book,
                             RedirectAttributes redirectAttributes) {
        try {
            // Получаем существующую книгу из базы
            Book existingBook = bookRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Книга не найдена"));

            // Обновляем поля
            existingBook.setTitle(book.getTitle());
            existingBook.setDescription(book.getDescription());
            existingBook.setIsbn(book.getIsbn());
            existingBook.setPublicationYear(book.getPublicationYear());
            existingBook.setPublisher(book.getPublisher());
            existingBook.setPages(book.getPages());
            existingBook.setLanguage(book.getLanguage());
            existingBook.setCoverImage(book.getCoverImage());
            existingBook.setAvailable(book.isAvailable());

            // Обновляем автора и жанр
            if (book.getAuthor() != null) {
                existingBook.setAuthor(book.getAuthor());
            }
            if (book.getGenre() != null) {
                existingBook.setGenre(book.getGenre());
            }

            bookRepository.save(existingBook);
            redirectAttributes.addFlashAttribute("success", "Книга успешно обновлена!");
            return "redirect:/admin/books";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при обновлении книги: " + e.getMessage());
            return "redirect:/admin/books/" + id + "/edit";
        }
    }

    @GetMapping("/{id}/delete")
    public String deleteBook(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            bookRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Книга успешно удалена!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при удалении книги: " + e.getMessage());
        }
        return "redirect:/admin/books";
    }

    @GetMapping("/{id}")
    public String viewBook(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Book> bookOptional = bookRepository.findById(id);
        if (bookOptional.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Книга не найдена");
            return "redirect:/admin/books";
        }

        model.addAttribute("book", bookOptional.get());
        return "admin/books/details";
    }

    @GetMapping("/{id}/toggle-availability")
    public String toggleAvailability(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<Book> bookOptional = bookRepository.findById(id);
        if (bookOptional.isPresent()) {
            Book book = bookOptional.get();
            book.setAvailable(!book.isAvailable());
            bookRepository.save(book);

            String status = book.isAvailable() ? "доступна" : "недоступна";
            redirectAttributes.addFlashAttribute("success",
                    "Книга теперь " + status + " для чтения");
        } else {
            redirectAttributes.addFlashAttribute("error", "Книга не найдена");
        }
        return "redirect:/admin/books";
    }
}