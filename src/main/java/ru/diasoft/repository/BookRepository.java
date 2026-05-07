package ru.diasoft.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.diasoft.model.Book;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    @EntityGraph(attributePaths = {"author", "genre"})
    List<Book> findAll();

    @EntityGraph(attributePaths = {"author", "genre"})
    Optional<Book> findById(Long id);

    @EntityGraph(attributePaths = {"author", "genre", "comments"})
    @Query("SELECT b FROM Book b WHERE b.id = :id")
    Optional<Book> findByIdWithComments(@Param("id") Long id);

    @EntityGraph(attributePaths = {"author", "genre"})
    List<Book> findByAuthorId(Long authorId);

    @EntityGraph(attributePaths = {"author", "genre"})
    List<Book> findByGenreId(Long genreId);

    @EntityGraph(attributePaths = {"author", "genre"})
    List<Book> findByTitleContainingIgnoreCase(String title);
}
