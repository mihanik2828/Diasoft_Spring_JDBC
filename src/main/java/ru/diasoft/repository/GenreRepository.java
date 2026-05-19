package ru.diasoft.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.diasoft.model.Genre;

import java.util.Optional;

@Repository
public interface GenreRepository extends JpaRepository<Genre, Long> {

    Optional<Genre> findByName(String name);

    @Query("SELECT g FROM Genre g LEFT JOIN FETCH g.books WHERE g.id = :id")
    Optional<Genre> findByIdWithBooks(@Param("id") Long id);
}