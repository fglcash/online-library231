package com.library.onlinelibrary.controller;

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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/books")
public class BookController {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final GenreRepository genreRepository;

    public BookController(BookRepository bookRepository,
                          AuthorRepository authorRepository,
                          GenreRepository genreRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
        this.genreRepository = genreRepository;
    }

    @GetMapping
    public String listBooks(@RequestParam(value = "page", defaultValue = "0") int page,
                            @RequestParam(value = "size", defaultValue = "12") int size,
                            @RequestParam(value = "sort", defaultValue = "title") String sort,
                            @RequestParam(value = "direction", defaultValue = "asc") String direction,
                            Model model) {

        Sort.Direction sortDirection = direction.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));

        Page<Book> booksPage = bookRepository.findAll(pageable);

        model.addAttribute("booksPage", booksPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", booksPage.getTotalPages());
        model.addAttribute("totalItems", booksPage.getTotalElements());
        model.addAttribute("sort", sort);
        model.addAttribute("direction", direction);

        return "books/list";
    }

    @GetMapping("/{id}")
    public String bookDetails(@PathVariable Long id, Model model) {
        Optional<Book> bookOptional = bookRepository.findById(id);

        if (bookOptional.isEmpty()) {
            model.addAttribute("error", "Книга не найдена");
            return "error/404";
        }

        Book book = bookOptional.get();

        // Похожие книги (того же автора или жанра, исключая текущую книгу)
        List<Book> similarBooks = bookRepository.findByAuthorIdOrGenreId(
                book.getAuthor().getId(), book.getGenre().getId(), id);

        model.addAttribute("book", book);
        model.addAttribute("similarBooks", similarBooks);

        return "books/details";
    }

    @GetMapping("/author/{authorId}")
    public String booksByAuthor(@PathVariable Long authorId,
                                @RequestParam(value = "page", defaultValue = "0") int page,
                                @RequestParam(value = "size", defaultValue = "12") int size,
                                Model model) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Book> booksPage = bookRepository.findByAuthorId(authorId, pageable);

        var author = authorRepository.findById(authorId)
                .orElseThrow(() -> new RuntimeException("Автор не найден"));

        model.addAttribute("booksPage", booksPage);
        model.addAttribute("author", author);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", booksPage.getTotalPages());

        return "books/by-author";
    }

    @GetMapping("/genre/{genreId}")
    public String booksByGenre(@PathVariable Long genreId,
                               @RequestParam(value = "page", defaultValue = "0") int page,
                               @RequestParam(value = "size", defaultValue = "12") int size,
                               Model model) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Book> booksPage = bookRepository.findByGenreId(genreId, pageable);

        var genre = genreRepository.findById(genreId)
                .orElseThrow(() -> new RuntimeException("Жанр не найден"));

        model.addAttribute("booksPage", booksPage);
        model.addAttribute("genre", genre);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", booksPage.getTotalPages());

        return "books/by-genre";
    }

    @GetMapping("/available")
    public String availableBooks(@RequestParam(value = "page", defaultValue = "0") int page,
                                 @RequestParam(value = "size", defaultValue = "12") int size,
                                 Model model) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Book> booksPage = bookRepository.findByAvailableTrue(pageable);

        model.addAttribute("booksPage", booksPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", booksPage.getTotalPages());
        model.addAttribute("title", "Доступные книги");

        return "books/list";
    }

    @GetMapping("/search")
    public String searchBooks(@RequestParam(value = "q", required = false) String query,
                              @RequestParam(value = "page", defaultValue = "0") int page,
                              @RequestParam(value = "size", defaultValue = "12") int size,
                              Model model) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Book> booksPage;

        if (query != null && !query.trim().isEmpty()) {
            booksPage = bookRepository.searchBooks(query, pageable);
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

    // Новый метод для поиска по году издания
    @GetMapping("/year/{year}")
    public String booksByYear(@PathVariable Integer year,
                              @RequestParam(value = "page", defaultValue = "0") int page,
                              @RequestParam(value = "size", defaultValue = "12") int size,
                              Model model) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Book> booksPage = bookRepository.findByPublicationYearWithPagination(year, pageable);

        model.addAttribute("booksPage", booksPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", booksPage.getTotalPages());
        model.addAttribute("year", year);
        model.addAttribute("title", "Книги " + year + " года");

        return "books/list";
    }
}