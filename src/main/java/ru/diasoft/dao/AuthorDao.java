package ru.diasoft.dao;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import ru.diasoft.model.Author;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Repository
public class AuthorDao {
    private final NamedParameterJdbcTemplate jdbc;

    public AuthorDao(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static class AuthorMapper implements RowMapper<Author> {
        @Override
        public Author mapRow(ResultSet rs, int rowNum) throws SQLException {
            return new Author(rs.getLong("id"), rs.getString("name"));
        }
    }

    public List<Author> findAll() {
        return jdbc.query("SELECT id, name FROM authors", new AuthorMapper());
    }

    public Optional<Author> findById(Long id) {
        SqlParameterSource params = new MapSqlParameterSource("id", id);
        List<Author> authors = jdbc.query(
                "SELECT id, name FROM authors WHERE id = :id",
                params,
                new AuthorMapper()
        );
        return authors.isEmpty() ? Optional.empty() : Optional.of(authors.get(0));
    }

    public Author save(Author author) {
        if (author.getId() == null) {
            return insert(author);
        } else {
            return update(author);
        }
    }

    private Author insert(Author author) {
        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("name", author.getName());
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update("INSERT INTO authors (name) VALUES (:name)",
                params, keyHolder, new String[]{"id"});
        author.setId(keyHolder.getKey().longValue());
        return author;
    }

    private Author update(Author author) {
        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", author.getId())
                .addValue("name", author.getName());
        jdbc.update("UPDATE authors SET name = :name WHERE id = :id", params);
        return author;
    }

    public void deleteById(Long id) {
        SqlParameterSource params = new MapSqlParameterSource("id", id);
        jdbc.update("DELETE FROM authors WHERE id = :id", params);
    }
}