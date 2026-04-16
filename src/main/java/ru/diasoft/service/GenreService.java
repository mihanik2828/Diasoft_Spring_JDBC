package ru.diasoft.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.diasoft.dao.GenreDao;
import ru.diasoft.model.Genre;

import java.util.List;
import java.util.Optional;

@Service
public class GenreService {
    private final GenreDao genreDao;

    public GenreService(GenreDao genreDao) {
        this.genreDao = genreDao;
    }

    @Transactional(readOnly = true)
    public List<Genre> getAllGenres() {
        return genreDao.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Genre> getGenreById(Long id) {
        return genreDao.findById(id);
    }

    @Transactional
    public Genre createGenre(String name) {
        Genre genre = new Genre(null, name);
        return genreDao.save(genre);
    }

    @Transactional
    public Optional<Genre> updateGenre(Long id, String name) {
        return genreDao.findById(id)
                .map(genre -> {
                    genre.setName(name);
                    return genreDao.save(genre);
                });
    }

    @Transactional
    public boolean deleteGenre(Long id) {
        return genreDao.findById(id)
                .map(genre -> {
                    genreDao.deleteById(id);
                    return true;
                })
                .orElse(false);
    }
}