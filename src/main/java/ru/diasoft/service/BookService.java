package ru.diasoft.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.diasoft.model.Author;
import ru.diasoft.model.Book;
import ru.diasoft.model.Comment;
import ru.diasoft.model.Genre;
import ru.diasoft.repository.AuthorRepository;
import ru.diasoft.repository.BookRepository;
import ru.diasoft.repository.CommentRepository;
import ru.diasoft.repository.GenreRepository;

import java.util.List;
import java.util.Optional;

@Service
public class BookService {
    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final GenreRepository genreRepository;
    private final CommentRepository commentRepository;

    public BookService(BookRepository bookRepository,
                       AuthorRepository authorRepository,
                       GenreRepository genreRepository,
                       CommentRepository commentRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
        this.genreRepository = genreRepository;
        this.commentRepository = commentRepository;
    }

    @Transactional(readOnly = true)
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Book> getBookById(Long id) {
        return bookRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<Book> getBookWithComments(Long id) {
        return bookRepository.findByIdWithComments(id);
    }

    @Transactional
    public Book createBook(String title, Long authorId, Long genreId) {
        Author author = authorRepository.findById(authorId)
                .orElseThrow(() -> new IllegalArgumentException("Author not found"));
        Genre genre = genreRepository.findById(genreId)
                .orElseThrow(() -> new IllegalArgumentException("Genre not found"));

        Book book = new Book(null, title, author, genre);
        return bookRepository.save(book);
    }

    @Transactional
    public Optional<Book> updateBook(Long id, String title, Long authorId, Long genreId) {
        return bookRepository.findById(id)
                .map(book -> {
                    book.setTitle(title);

                    if (authorId != null) {
                        Author author = authorRepository.findById(authorId)
                                .orElseThrow(() -> new IllegalArgumentException("Author not found"));
                        book.setAuthor(author);
                    }

                    if (genreId != null) {
                        Genre genre = genreRepository.findById(genreId)
                                .orElseThrow(() -> new IllegalArgumentException("Genre not found"));
                        book.setGenre(genre);
                    }

                    return bookRepository.save(book);
                });
    }

    @Transactional
    public boolean deleteBook(Long id) {
        return bookRepository.findById(id)
                .map(book -> {
                    bookRepository.delete(book);
                    return true;
                })
                .orElse(false);
    }

    @Transactional(readOnly = true)
    public List<Book> getBooksByAuthor(Long authorId) {
        return bookRepository.findByAuthorId(authorId);
    }

    @Transactional(readOnly = true)
    public List<Book> getBooksByGenre(Long genreId) {
        return bookRepository.findByGenreId(genreId);
    }

    // Комментарии
    @Transactional
    public Comment addComment(Long bookId, String text) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found"));

        Comment comment = new Comment(null, text, book);
        return commentRepository.save(comment);
    }

    @Transactional(readOnly = true)
    public List<Comment> getCommentsByBookId(Long bookId) {
        return commentRepository.findByBookId(bookId);
    }

    @Transactional
    public Optional<Comment> updateComment(Long commentId, String text) {
        return commentRepository.findById(commentId)
                .map(comment -> {
                    comment.setText(text);
                    return commentRepository.save(comment);
                });
    }

    @Transactional
    public boolean deleteComment(Long commentId) {
        return commentRepository.findById(commentId)
                .map(comment -> {
                    commentRepository.delete(comment);
                    return true;
                })
                .orElse(false);
    }
}