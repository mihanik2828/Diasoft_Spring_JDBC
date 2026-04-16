package ru.diasoft.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.diasoft.dao.BookDao;
import ru.diasoft.model.Book;

import java.util.List;
import java.util.Optional;

@Service
public class BookService {
    private final BookDao bookDao;

    public BookService(BookDao bookDao) {
        this.bookDao = bookDao;
    }

    @Transactional(readOnly = true)
    public List<Book> getAllBooks() {
        return bookDao.findAll();
    }

    @Transactional(readOnly = true)
    public List<Book> getAllBooksWithDetails() {
        return bookDao.findAllWithDetails();
    }

    @Transactional(readOnly = true)
    public Optional<Book> getBookById(Long id) {
        return bookDao.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<Book> getBookByIdWithDetails(Long id) {
        return bookDao.findByIdWithDetails(id);
    }

    @Transactional
    public Book createBook(String title, Long authorId, Long genreId) {
        Book book = new Book(null, title, authorId, genreId);
        return bookDao.save(book);
    }

    @Transactional
    public Optional<Book> updateBook(Long id, String title, Long authorId, Long genreId) {
        return bookDao.findById(id)
                .map(book -> {
                    book.setTitle(title);
                    book.setAuthorId(authorId);
                    book.setGenreId(genreId);
                    return bookDao.save(book);
                });
    }

    @Transactional
    public boolean deleteBook(Long id) {
        return bookDao.findById(id)
                .map(book -> {
                    bookDao.deleteById(id);
                    return true;
                })
                .orElse(false);
    }
}