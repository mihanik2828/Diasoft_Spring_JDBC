package ru.diasoft.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.diasoft.model.Genre;
import ru.diasoft.repository.GenreRepository;

import java.util.List;
import java.util.Optional;

@Service
public class GenreService {
    private final GenreRepository GenreRepository;

    public GenreService(GenreRepository GenreRepository) {
        this.GenreRepository = GenreRepository;
    }

    @Transactional(readOnly = true)
    public List<Genre> getAllGenres() {
        return GenreRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Genre> getGenreById(Long id) {
        return GenreRepository.findById(id);
    }

    @Transactional
    public Genre createGenre(String name) {
        Genre Genre = new Genre(null, name);
        return GenreRepository.save(Genre);
    }

    @Transactional
    public Optional<Genre> updateGenre(Long id, String name) {
        return GenreRepository.findById(id)
                .map(Genre -> {
                    Genre.setName(name);
                    return GenreRepository.save(Genre);
                });
    }

    @Transactional
    public boolean deleteGenre(Long id) {
        return GenreRepository.findById(id)
                .map(Genre -> {
                    GenreRepository.delete(Genre);
                    return true;
                })
                .orElse(false);
    }
}