package ru.diasoft.dao;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import ru.diasoft.model.Genre;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Repository
public class GenreDao {
    private final NamedParameterJdbcTemplate jdbc;

    public GenreDao(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static class GenreMapper implements RowMapper<Genre> {
        @Override
        public Genre mapRow(ResultSet rs, int rowNum) throws SQLException {
            return new Genre(rs.getLong("id"), rs.getString("name"));
        }
    }

    public List<Genre> findAll() {
        return jdbc.query("SELECT id, name FROM genres", new GenreMapper());
    }

    public Optional<Genre> findById(Long id) {
        SqlParameterSource params = new MapSqlParameterSource("id", id);
        List<Genre> genres = jdbc.query(
                "SELECT id, name FROM genres WHERE id = :id",
                params,
                new GenreMapper()
        );
        return genres.isEmpty() ? Optional.empty() : Optional.of(genres.get(0));
    }

    public Genre save(Genre genre) {
        if (genre.getId() == null) {
            return insert(genre);
        } else {
            return update(genre);
        }
    }

    private Genre insert(Genre genre) {
        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("name", genre.getName());
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update("INSERT INTO genres (name) VALUES (:name)",
                params, keyHolder, new String[]{"id"});
        genre.setId(keyHolder.getKey().longValue());
        return genre;
    }

    private Genre update(Genre genre) {
        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", genre.getId())
                .addValue("name", genre.getName());
        jdbc.update("UPDATE genres SET name = :name WHERE id = :id", params);
        return genre;
    }

    public void deleteById(Long id) {
        SqlParameterSource params = new MapSqlParameterSource("id", id);
        jdbc.update("DELETE FROM genres WHERE id = :id", params);
    }
}