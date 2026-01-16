package com.library.onlinelibrary.service;

import com.library.onlinelibrary.entity.Genre;
import com.library.onlinelibrary.exception.ResourceNotFoundException;
import com.library.onlinelibrary.exception.DuplicateResourceException;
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
public class GenreService {

    private final GenreRepository genreRepository;

    private static final String GENRE_NOT_FOUND = "Жанр с ID %d не найден";
    private static final String GENRE_EXISTS = "Жанр с названием '%s' уже существует";

    @Transactional
    public Genre createGenre(Genre genre) {
        log.debug("Создание нового жанра: {}", genre.getName());

        if (genreRepository.existsByName(genre.getName())) {
            throw new DuplicateResourceException(
                    String.format(GENRE_EXISTS, genre.getName())
            );
        }

        Genre savedGenre = genreRepository.save(genre);
        log.info("Жанр создан: {} (ID: {})", savedGenre.getName(), savedGenre.getId());

        return savedGenre;
    }

    @Transactional
    public Genre updateGenre(Long id, Genre genreDetails) {
        log.debug("Обновление жанра с ID: {}", id);

        Genre genre = findGenreById(id);

        if (!genre.getName().equals(genreDetails.getName()) &&
                genreRepository.existsByName(genreDetails.getName())) {
            throw new DuplicateResourceException(
                    String.format(GENRE_EXISTS, genreDetails.getName())
            );
        }

        genre.setName(genreDetails.getName());
        genre.setDescription(genreDetails.getDescription());

        Genre updatedGenre = genreRepository.save(genre);
        log.info("Жанр обновлен: {} (ID: {})", updatedGenre.getName(), updatedGenre.getId());

        return updatedGenre;
    }

    @Transactional
    public void deleteGenre(Long id) {
        log.debug("Удаление жанра с ID: {}", id);

        Genre genre = findGenreById(id);

        if (!genre.getBooks().isEmpty()) {
            throw new IllegalStateException(
                    "Невозможно удалить жанр, у которого есть книги. Сначала удалите все книги жанра."
            );
        }

        genreRepository.delete(genre);
        log.info("Жанр удален: {} (ID: {})", genre.getName(), id);
    }

    public Genre getGenreById(Long id) {
        return findGenreById(id);
    }

    public Page<Genre> getAllGenres(Pageable pageable) {
        return genreRepository.findAll(pageable);
    }

    public Page<Genre> searchGenresByName(String name, Pageable pageable) {
        return genreRepository.findByNameContainingIgnoreCase(name, pageable);
    }

    public Page<Genre> getPopularGenres(Pageable pageable) {
        return genreRepository.findPopularGenres(pageable);
    }

    public List<Genre> getGenresWithBooks() {
        return genreRepository.findGenresWithBooks();
    }