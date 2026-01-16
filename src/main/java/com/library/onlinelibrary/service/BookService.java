package com.library.onlinelibrary.service;

import com.library.onlinelibrary.entity.Book;
import com.library.onlinelibrary.entity.Author;
import com.library.onlinelibrary.entity.Genre;
import com.library.onlinelibrary.exception.ResourceNotFoundException;
import com.library.onlinelibrary.exception.DuplicateResourceException;
import com.library.onlinelibrary.repository.BookRepository;
import com.library.onlinelibrary.repository.AuthorRepository;
import com.library.onlinelibrary.repository.GenreRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final GenreRepository genreRepository;

    private static final String BOOK_NOT_FOUND = "Книга с ID %d не найдена";
    private static final String ISBN_EXISTS = "Книга с ISBN '%s' уже существует";
    private static final String AUTHOR_NOT_FOUND = "Автор с ID %d не найден";
    private static final String GENRE_NOT_FOUND = "Жанр с ID %d не найден";

    @Transactional
    public Book createBook(Book book) {
        log.debug("Создание новой книги: {}", book.getTitle());

        validateBookForCreation(book);

        Book savedBook = bookRepository.save(book);
        log.info("Книга создана: {} (ISBN: {}, ID: {})",
                savedBook.getTitle(), savedBook.getIsbn(), savedBook.getId());

        return savedBook;
    }

    @Transactional
    public Book updateBook(Long id, Book bookDetails) {
        log.debug("Обновление книги с ID: {}", id);

        Book book = findBookById(id);

        if (!book.getIsbn().equals(bookDetails.getIsbn()) &&
                bookRepository.existsByIsbn(bookDetails.getIsbn())) {
            throw new DuplicateResourceException(
                    String.format(ISBN_EXISTS, bookDetails.getIsbn())
            );
        }

        updateBookFields(book, bookDetails);

        Book updatedBook = bookRepository.save(book);
        log.info("Книга обновлена: {} (ID: {})", updatedBook.getTitle(), updatedBook.getId());

        return updatedBook;
    }

    @Transactional
    public void deleteBook(Long id) {
        log.debug("Удаление книги с ID: {}", id);

        Book book = findBookById(id);
        bookRepository.delete(book);

        log.info("Книга удалена: {} (ID: {})", book.getTitle(), id);
    }

    public Book getBookById(Long id) {
        return findBookById(id);
    }

    public Page<Book> getAllBooks(Pageable pageable) {
        return bookRepository.findAll(pageable);
    }

    public Page<Book> getAvailableBooks(Pageable pageable) {
        return bookRepository.findByAvailableTrue(pageable);
    }

    public Page<Book> searchBooks(String keyword, Pageable pageable) {
        return bookRepository.universalSearch(keyword, pageable);
    }

    public Page<Book> getBooksByAuthor(Long authorId, Pageable pageable) {
        if (!authorRepository.existsById(authorId)) {
            throw new ResourceNotFoundException(String.format(AUTHOR_NOT_FOUND, authorId));
        }
        return bookRepository.findByAuthorId(authorId, pageable);
    }

    public Page<Book> getBooksByGenre(Long genreId, Pageable pageable) {
        if (!genreRepository.existsById(genreId)) {
            throw new ResourceNotFoundException(String.format(GENRE_NOT_FOUND, genreId));
        }
        return bookRepository.findByGenreId(genreId, pageable);
    }

    public Page<Book> getBooksByCriteria(Long authorId, Long genreId, Boolean available, Pageable pageable) {
        return bookRepository.findByCriteria(authorId, genreId, available, pageable);
    }

    public Page<Book> getNewestBooks(Pageable pageable) {
        return bookRepository.findNewestBooks(pageable);
    }

    public List<Book> getSimilarBooks(Long bookId) {
        Book book = findBookById(bookId);
        return bookRepository.findSimilarBooks(
                book.getAuthor().getId(),
                book.getGenre().getId(),
                bookId
        );
    }

    @Transactional
    public Book updateBookAvailability(Long id, boolean available) {
        log.debug("Обновление доступности книги с ID: {} на {}", id, available);

        Book book = findBookById(id);
        book.updateAvailability(available);

        Book updatedBook = bookRepository.save(book);
        log.info("Доступность книги обновлена: {} (ID: {}) - доступно: {}",
                updatedBook.getTitle(), updatedBook.getId(), available);

        return updatedBook;
    }

    public long countBooks() {
        return bookRepository.count();
    }

    public long countAvailableBooks() {
        return bookRepository.countByAvailable(true);
    }

    public boolean bookExists(String isbn) {
        return bookRepository.existsByIsbn(isbn);
    }

    public Book getBookByIsbn(String isbn) {
        return bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new ResourceNotFoundException("Книга с ISBN '" + isbn + "' не найдена"));
    }

    @Transactional
    public Book createBookWithReferences(Book book, Long authorId, Long genreId) {
        Author author = authorRepository.findById(authorId)
                .orElseThrow(() -> new ResourceNotFoundException(String.format(AUTHOR_NOT_FOUND, authorId)));

        Genre genre = genreRepository.findById(genreId)
                .orElseThrow(() -> new ResourceNotFoundException(String.format(GENRE_NOT_FOUND, genreId)));

        book.setAuthor(author);
        book.setGenre(genre);

        return createBook(book);
    }

    private void validateBookForCreation(Book book) {
        if (bookRepository.existsByIsbn(book.getIsbn())) {
            throw new DuplicateResourceException(
                    String.format(ISBN_EXISTS, book.getIsbn())
            );
        }

        if (book.getAuthor() == null || book.getAuthor().getId() == null ||
                !authorRepository.existsById(book.getAuthor().getId())) {
            throw new ResourceNotFoundException("Автор не указан или не существует");
        }

        if (book.getGenre() == null || book.getGenre().getId() == null ||
                !genreRepository.existsById(book.getGenre().getId())) {
            throw new ResourceNotFoundException("Жанр не указан или не существует");
        }
    }

    private void updateBookFields(Book book, Book bookDetails) {
        book.setTitle(bookDetails.getTitle());
        book.setDescription(bookDetails.getDescription());
        book.setIsbn(bookDetails.getIsbn());
        book.setPublicationYear(bookDetails.getPublicationYear());
        book.setPublisher(bookDetails.getPublisher());
        book.setPages(bookDetails.getPages());
        book.setLanguage(bookDetails.getLanguage());
        book.setCoverImageUrl(bookDetails.getCoverImageUrl());
        book.setAvailable(bookDetails.isAvailable());

        if (bookDetails.getAuthor() != null && bookDetails.getAuthor().getId() != null) {
            Author author = authorRepository.findById(bookDetails.getAuthor().getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            String.format(AUTHOR_NOT_FOUND, bookDetails.getAuthor().getId())
                    ));
            book.setAuthor(author);
        }

        if (bookDetails.getGenre() != null && bookDetails.getGenre().getId() != null) {
            Genre genre = genreRepository.findById(bookDetails.getGenre().getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            String.format(GENRE_NOT_FOUND, bookDetails.getGenre().getId())
                    ));
            book.setGenre(genre);
        }
    }

    private Book findBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(BOOK_NOT_FOUND, id)
                ));
    }
}