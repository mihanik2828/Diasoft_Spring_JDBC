package ru.diasoft.dao;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.jdbc.Sql;
import ru.diasoft.model.Author;
import ru.diasoft.repository.AuthorRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Sql(scripts = "classpath:test-data.sql")
class AuthorRepositoryTest {

    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void findAll() {
        List<Author> authors = authorRepository.findAll();
        assertThat(authors).hasSize(3);
        assertThat(authors.get(0).getName()).isEqualTo("Джордж Оруэлл");
    }

    @Test
    void findById() {
        Optional<Author> author = authorRepository.findById(1L);
        assertThat(author).isPresent();
        assertThat(author.get().getName()).isEqualTo("Джордж Оруэлл");
    }

    @Test
    void findByIdWithBooks() {
        Optional<Author> author = authorRepository.findByIdWithBooks(1L);
        assertThat(author).isPresent();
        // У Оруэлла в тестовых данных две книги
        assertThat(author.get().getBooks()).hasSize(2);
        assertThat(author.get().getBooks().get(0).getTitle()).isNotNull();
    }

    @Test
    void saveNewAuthor() {
        Author newAuthor = new Author(null, "Лев Толстой");
        Author saved = authorRepository.save(newAuthor);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getName()).isEqualTo("Лев Толстой");
    }

    @Test
    void updateAuthor() {
        Optional<Author> existing = authorRepository.findById(1L);
        assertThat(existing).isPresent();

        Author author = existing.get();
        author.setName("Джордж Оруэлл (обновлено)");
        authorRepository.save(author);

        Author updated = entityManager.find(Author.class, 1L);
        assertThat(updated.getName()).isEqualTo("Джордж Оруэлл (обновлено)");
    }

    @Test
    void deleteById() {
        authorRepository.deleteById(1L);
        Author deleted = entityManager.find(Author.class, 1L);
        assertThat(deleted).isNull();
    }

    @Test
    void findByName() {
        Optional<Author> author = authorRepository.findByName("Джоан Роулинг");
        assertThat(author).isPresent();
        assertThat(author.get().getId()).isEqualTo(2L);
    }
}