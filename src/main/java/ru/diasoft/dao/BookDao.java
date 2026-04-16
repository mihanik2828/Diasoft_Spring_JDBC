package ru.diasoft.dao;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import ru.diasoft.model.Author;
import ru.diasoft.model.Book;
import ru.diasoft.model.Genre;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Repository
public class BookDao {
    private final NamedParameterJdbcTemplate jdbc;

    public BookDao(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static class BookMapper implements RowMapper<Book> {
        @Override
        public Book mapRow(ResultSet rs, int rowNum) throws SQLException {
            Book book = new Book();
            book.setId(rs.getLong("id"));
            book.setTitle(rs.getString("title"));
            book.setAuthorId(rs.getLong("author_id"));
            book.setGenreId(rs.getLong("genre_id"));
            return book;
        }
    }

    private static class BookWithDetailsMapper implements RowMapper<Book> {
        @Override
        public Book mapRow(ResultSet rs, int rowNum) throws SQLException {
            Book book = new Book();
            book.setId(rs.getLong("id"));
            book.setTitle(rs.getString("title"));
            book.setAuthorId(rs.getLong("author_id"));
            book.setGenreId(rs.getLong("genre_id"));

            Author author = new Author();
            author.setId(rs.getLong("author_id"));
            author.setName(rs.getString("author_name"));
            book.setAuthor(author);

            Genre genre = new Genre();
            genre.setId(rs.getLong("genre_id"));
            genre.setName(rs.getString("genre_name"));
            book.setGenre(genre);

            return book;
        }
    }

    public List<Book> findAll() {
        return jdbc.query("SELECT id, title, author_id, genre_id FROM books", new BookMapper());
    }

    public List<Book> findAllWithDetails() {
        String sql = "SELECT b.id, b.title, b.author_id, a.name AS author_name, " +
                "b.genre_id, g.name AS genre_name " +
                "FROM books b " +
                "JOIN authors a ON b.author_id = a.id " +
                "JOIN genres g ON b.genre_id = g.id";
        return jdbc.query(sql, new BookWithDetailsMapper());
    }

    public Optional<Book> findById(Long id) {
        SqlParameterSource params = new MapSqlParameterSource("id", id);
        List<Book> books = jdbc.query(
                "SELECT id, title, author_id, genre_id FROM books WHERE id = :id",
                params,
                new BookMapper()
        );
        return books.isEmpty() ? Optional.empty() : Optional.of(books.get(0));
    }

    public Optional<Book> findByIdWithDetails(Long id) {
        SqlParameterSource params = new MapSqlParameterSource("id", id);
        String sql = "SELECT b.id, b.title, b.author_id, a.name AS author_name, " +
                "b.genre_id, g.name AS genre_name " +
                "FROM books b " +
                "JOIN authors a ON b.author_id = a.id " +
                "JOIN genres g ON b.genre_id = g.id " +
                "WHERE b.id = :id";
        List<Book> books = jdbc.query(sql, params, new BookWithDetailsMapper());
        return books.isEmpty() ? Optional.empty() : Optional.of(books.get(0));
    }

    public Book save(Book book) {
        if (book.getId() == null) {
            return insert(book);
        } else {
            return update(book);
        }
    }

    private Book insert(Book book) {
        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("title", book.getTitle())
                .addValue("authorId", book.getAuthorId())
                .addValue("genreId", book.getGenreId());
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update("INSERT INTO books (title, author_id, genre_id) VALUES (:title, :authorId, :genreId)",
                params, keyHolder, new String[]{"id"});
        book.setId(keyHolder.getKey().longValue());
        return book;
    }

    private Book update(Book book) {
        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", book.getId())
                .addValue("title", book.getTitle())
                .addValue("authorId", book.getAuthorId())
                .addValue("genreId", book.getGenreId());
        jdbc.update("UPDATE books SET title = :title, author_id = :authorId, genre_id = :genreId WHERE id = :id",
                params);
        return book;
    }

    public void deleteById(Long id) {
        SqlParameterSource params = new MapSqlParameterSource("id", id);
        jdbc.update("DELETE FROM books WHERE id = :id", params);
    }
}