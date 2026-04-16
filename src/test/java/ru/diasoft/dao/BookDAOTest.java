package ru.diasoft.dao;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.jdbc.Sql;
import ru.diasoft.model.Book;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@JdbcTest
@Import(BookDao.class)
@Sql(scripts = "classpath:test-data.sql")
class BookDaoTest {

    @Autowired
    private BookDao bookDao;

    @Test
    void findAll() {
        List<Book> books = bookDao.findAll();
        assertThat(books).hasSize(5);
        assertThat(books.get(0).getTitle()).isEqualTo("1984");
    }

    @Test
    void findById() {
        Optional<Book> book = bookDao.findById(1L);
        assertThat(book).isPresent();
        assertThat(book.get().getTitle()).isEqualTo("1984");
    }

    @Test
    void saveNewBook() {
        Book newBook = new Book(null, "Гарри Поттер и Тайная комната", 2L, 2L);
        Book saved = bookDao.save(newBook);
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getTitle()).isEqualTo("Гарри Поттер и Тайная комната");

        List<Book> allBooks = bookDao.findAll();
        assertThat(allBooks).hasSize(6);
    }

    @Test
    void updateBook() {
        Optional<Book> existing = bookDao.findById(1L);
        assertThat(existing).isPresent();

        Book book = existing.get();
        book.setTitle("1984 (специальное издание)");
        bookDao.save(book);

        Optional<Book> updated = bookDao.findById(1L);
        assertThat(updated).isPresent();
        assertThat(updated.get().getTitle()).isEqualTo("1984 (специальное издание)");
    }

    @Test
    void deleteById() {
        bookDao.deleteById(1L);
        Optional<Book> deleted = bookDao.findById(1L);
        assertThat(deleted).isEmpty();

        List<Book> allBooks = bookDao.findAll();
        assertThat(allBooks).hasSize(4);
    }

    @Test
    void findAllWithDetails() {
        List<Book> books = bookDao.findAllWithDetails();
        assertThat(books).hasSize(5);
        assertThat(books.get(0).getAuthor()).isNotNull();
        assertThat(books.get(0).getAuthor().getName()).isEqualTo("Джордж Оруэлл");
        assertThat(books.get(0).getGenre()).isNotNull();
        assertThat(books.get(0).getGenre().getName()).isEqualTo("Антиутопия");
    }
}