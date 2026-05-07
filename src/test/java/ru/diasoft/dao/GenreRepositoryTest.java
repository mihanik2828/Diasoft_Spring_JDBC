package ru.diasoft.dao;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.jdbc.Sql;
import ru.diasoft.model.Genre;
import ru.diasoft.repository.GenreRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Sql(scripts = "classpath:test-data.sql")
class GenreRepositoryTest {

    @Autowired
    private GenreRepository genreRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void findAll() {
        List<Genre> genres = genreRepository.findAll();
        assertThat(genres).hasSize(3);
        assertThat(genres.get(0).getName()).isEqualTo("Антиутопия");
    }

    @Test
    void findById() {
        Optional<Genre> genre = genreRepository.findById(1L);
        assertThat(genre).isPresent();
        assertThat(genre.get().getName()).isEqualTo("Антиутопия");
    }

    @Test
    void findByIdWithBooks() {
        Optional<Genre> genre = genreRepository.findByIdWithBooks(1L);
        assertThat(genre).isPresent();
        // У антиутопии – одна книга
        assertThat(genre.get().getBooks()).hasSize(1);
        assertThat(genre.get().getBooks().get(0).getTitle()).isEqualTo("1984");
    }

    @Test
    void saveNewGenre() {
        Genre newGenre = new Genre(null, "Научная фантастика");
        Genre saved = genreRepository.save(newGenre);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getName()).isEqualTo("Научная фантастика");
    }

    @Test
    void updateGenre() {
        Optional<Genre> existing = genreRepository.findById(1L);
        assertThat(existing).isPresent();

        Genre genre = existing.get();
        genre.setName("Классическая антиутопия");
        genreRepository.save(genre);

        Genre updated = entityManager.find(Genre.class, 1L);
        assertThat(updated.getName()).isEqualTo("Классическая антиутопия");
    }

    @Test
    void deleteById() {
        genreRepository.deleteById(1L);
        Genre deleted = entityManager.find(Genre.class, 1L);
        assertThat(deleted).isNull();
    }

    @Test
    void findByName() {
        Optional<Genre> genre = genreRepository.findByName("Фэнтези");
        assertThat(genre).isPresent();
        assertThat(genre.get().getId()).isEqualTo(2L);
    }
}