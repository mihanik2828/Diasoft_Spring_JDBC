package ru.diasoft.dao;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.jdbc.Sql;
import ru.diasoft.model.Author;
import ru.diasoft.model.Book;
import ru.diasoft.model.Genre;
import ru.diasoft.repository.BookRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Sql(scripts = "classpath:test-data.sql")
class BookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void findAll() {
        List<Book> books = bookRepository.findAll();
        assertThat(books).hasSize(5);
        assertThat(books.get(0).getAuthor()).isNotNull();
        assertThat(books.get(0).getGenre()).isNotNull();
    }

    @Test
    void findById() {
        Optional<Book> book = bookRepository.findById(1L);
        assertThat(book).isPresent();
        assertThat(book.get().getTitle()).isEqualTo("1984");
        assertThat(book.get().getAuthor().getName()).isEqualTo("Джордж Оруэлл");
    }

    @Test
    void findByIdWithComments() {
        Optional<Book> book = bookRepository.findByIdWithComments(1L);
        assertThat(book).isPresent();
        assertThat(book.get().getComments()).hasSize(2);
    }

    @Test
    void saveNewBook() {
        Author author = entityManager.find(Author.class, 1L);
        Genre genre = entityManager.find(Genre.class, 1L);

        Book newBook = new Book(null, "Новая книга", author, genre);
        Book saved = bookRepository.save(newBook);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getTitle()).isEqualTo("Новая книга");
    }

    @Test
    void deleteBook() {
        bookRepository.deleteById(1L);
        Optional<Book> deleted = bookRepository.findById(1L);
        assertThat(deleted).isEmpty();
    }
}