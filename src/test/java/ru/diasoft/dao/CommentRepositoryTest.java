package ru.diasoft.dao;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.jdbc.Sql;
import ru.diasoft.model.Book;
import ru.diasoft.model.Comment;
import ru.diasoft.repository.CommentRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Sql(scripts = "classpath:test-data.sql")
class CommentRepositoryTest {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void findByBookId() {
        List<Comment> comments = commentRepository.findByBookId(1L);
        assertThat(comments).hasSize(2);
        assertThat(comments.get(0).getText()).contains("Великая антиутопия");
    }

    @Test
    void saveComment() {
        Book book = entityManager.find(Book.class, 1L);
        Comment comment = new Comment(null, "Отличная книга!", book);
        Comment saved = commentRepository.save(comment);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getText()).isEqualTo("Отличная книга!");
        assertThat(saved.getCreatedAt()).isNotNull();
    }

    @Test
    void deleteComment() {
        commentRepository.deleteById(1L);
        Comment deleted = entityManager.find(Comment.class, 1L);
        assertThat(deleted).isNull();
    }
}