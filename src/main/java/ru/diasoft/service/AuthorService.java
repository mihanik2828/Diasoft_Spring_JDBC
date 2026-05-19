package ru.diasoft.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.diasoft.model.Author;
import ru.diasoft.repository.AuthorRepository;

import java.util.List;
import java.util.Optional;

@Service
public class AuthorService {
    private final AuthorRepository authorRepository;

    public AuthorService(AuthorRepository authorRepository) {
        this.authorRepository = authorRepository;
    }

    @Transactional(readOnly = true)
    public List<Author> getAllAuthors() {
        return authorRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Author> getAuthorById(Long id) {
        return authorRepository.findById(id);
    }

    @Transactional
    public Author createAuthor(String name) {
        Author author = new Author(null, name);
        return authorRepository.save(author);
    }

    @Transactional
    public Optional<Author> updateAuthor(Long id, String name) {
        return authorRepository.findById(id)
                .map(author -> {
                    author.setName(name);
                    return authorRepository.save(author);
                });
    }

    @Transactional
    public boolean deleteAuthor(Long id) {
        return authorRepository.findById(id)
                .map(author -> {
                    authorRepository.delete(author);
                    return true;
                })
                .orElse(false);
    }
}