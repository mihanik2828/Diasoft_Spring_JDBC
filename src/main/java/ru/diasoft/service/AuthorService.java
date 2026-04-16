package ru.diasoft.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.diasoft.dao.AuthorDao;
import ru.diasoft.model.Author;

import java.util.List;
import java.util.Optional;

@Service
public class AuthorService {
    private final AuthorDao authorDao;

    public AuthorService(AuthorDao authorDao) {
        this.authorDao = authorDao;
    }

    @Transactional(readOnly = true)
    public List<Author> getAllAuthors() {
        return authorDao.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Author> getAuthorById(Long id) {
        return authorDao.findById(id);
    }

    @Transactional
    public Author createAuthor(String name) {
        Author author = new Author(null, name);
        return authorDao.save(author);
    }

    @Transactional
    public Optional<Author> updateAuthor(Long id, String name) {
        return authorDao.findById(id)
                .map(author -> {
                    author.setName(name);
                    return authorDao.save(author);
                });
    }

    @Transactional
    public boolean deleteAuthor(Long id) {
        return authorDao.findById(id)
                .map(author -> {
                    authorDao.deleteById(id);
                    return true;
                })
                .orElse(false);
    }
}