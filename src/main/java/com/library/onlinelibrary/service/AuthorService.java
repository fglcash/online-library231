package com.library.onlinelibrary.service;

import com.library.onlinelibrary.entity.Author;
import com.library.onlinelibrary.exception.ResourceNotFoundException;
import com.library.onlinelibrary.exception.DuplicateResourceException;
import com.library.onlinelibrary.repository.AuthorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class AuthorService {

    private final AuthorRepository authorRepository;

    private static final String AUTHOR_NOT_FOUND = "Автор с ID %d не найден";
    private static final String AUTHOR_EXISTS = "Автор с именем '%s' уже существует";

    @Transactional
    public Author createAuthor(Author author) {
        log.debug("Создание нового автора: {}", author.getName());

        if (authorRepository.existsByName(author.getName())) {
            throw new DuplicateResourceException(
                    String.format(AUTHOR_EXISTS, author.getName())
            );
        }

        Author savedAuthor = authorRepository.save(author);
        log.info("Автор создан: {} (ID: {})", savedAuthor.getName(), savedAuthor.getId());

        return savedAuthor;
    }

    @Transactional
    public Author updateAuthor(Long id, Author authorDetails) {
        log.debug("Обновление автора с ID: {}", id);

        Author author = findAuthorById(id);

        if (!author.getName().equals(authorDetails.getName()) &&
                authorRepository.existsByName(authorDetails.getName())) {
            throw new DuplicateResourceException(
                    String.format(AUTHOR_EXISTS, authorDetails.getName())
            );
        }

        author.setName(authorDetails.getName());
        author.setBiography(authorDetails.getBiography());
        author.setBirthDate(authorDetails.getBirthDate());
        author.setCountry(authorDetails.getCountry());

        Author updatedAuthor = authorRepository.save(author);
        log.info("Автор обновлен: {} (ID: {})", updatedAuthor.getName(), updatedAuthor.getId());

        return updatedAuthor;
    }

    @Transactional
    public void deleteAuthor(Long id) {
        log.debug("Удаление автора с ID: {}", id);

        Author author = findAuthorById(id);

        if (!author.getBooks().isEmpty()) {
            throw new IllegalStateException(
                    "Невозможно удалить автора, у которого есть книги. Сначала удалите все книги автора."
            );
        }

        authorRepository.delete(author);
        log.info("Автор удален: {} (ID: {})", author.getName(), id);
    }

    public Author getAuthorById(Long id) {
        return findAuthorById(id);
    }

    public Page<Author> getAllAuthors(Pageable pageable) {
        return authorRepository.findAll(pageable);
    }

    public Page<Author> searchAuthorsByName(String name, Pageable pageable) {
        return authorRepository.findByNameContainingIgnoreCase(name, pageable);
    }

    public List<Author> getAuthorsByCountry(String country) {
        return authorRepository.findByCountryIgnoreCase(country);
    }

    public Page<Author> getPopularAuthors(Pageable pageable) {
        return authorRepository.findPopularAuthors(pageable);
    }

    public List<Author> getAuthorsWithBooks() {
        return authorRepository.findAuthorsWithBooks();
    }

    public List<Author> getAuthorsByFirstLetter(String letter) {
        if (letter == null || letter.trim().isEmpty() || letter.trim().length() != 1) {
            throw new IllegalArgumentException("Должна быть указана одна буква");
        }
        return authorRepository.findByFirstLetter(letter.trim().toLowerCase());
    }

    public long getBooksCountByAuthor(Long authorId) {
        return authorRepository.countBooksByAuthorId(authorId);
    }

    public boolean authorExists(String name) {
        return authorRepository.existsByName(name);
    }

    private Author findAuthorById(Long id) {
        return authorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(AUTHOR_NOT_FOUND, id)
                ));
    }

    public Author createAuthor(String name, String biography, LocalDate birthDate, String country) {
        Author author = Author.builder()
                .name(name)
                .biography(biography)
                .birthDate(birthDate)
                .country(country)
                .build();

        return createAuthor(author);
    }
}