package ru.diasoft.shell;

import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;
import org.springframework.shell.standard.ShellOption;
import ru.diasoft.model.Author;
import ru.diasoft.service.AuthorService;

import java.util.List;
import java.util.Optional;

@ShellComponent
public class AuthorCommands {
    private final AuthorService authorService;

    public AuthorCommands(AuthorService authorService) {
        this.authorService = authorService;
    }

    @ShellMethod(key = "list-authors", value = "Show all authors")
    public String listAuthors() {
        List<Author> authors = authorService.getAllAuthors();
        if (authors.isEmpty()) {
            return "No authors found";
        }
        StringBuilder sb = new StringBuilder();
        for (Author author : authors) {
            sb.append(String.format("[%d] %s\n", author.getId(), author.getName()));
        }
        return sb.toString();
    }

    @ShellMethod(key = "get-author", value = "Get author by id")
    public String getAuthor(@ShellOption Long id) {
        Optional<Author> authorOpt = authorService.getAuthorById(id);
        return authorOpt.map(author -> String.format("[%d] %s", author.getId(), author.getName()))
                .orElse("Author not found");
    }

    @ShellMethod(key = "add-author", value = "Add a new author: add-author --name NAME")
    public String addAuthor(@ShellOption String name) {
        Author author = authorService.createAuthor(name);
        return String.format("Author created with id %d", author.getId());
    }

    @ShellMethod(key = "update-author", value = "Update author name: update-author --id ID --name NAME")
    public String updateAuthor(@ShellOption Long id, @ShellOption String name) {
        Optional<Author> updated = authorService.updateAuthor(id, name);
        return updated.map(a -> "Author updated").orElse("Author not found");
    }

    @ShellMethod(key = "delete-author", value = "Delete author by id")
    public String deleteAuthor(@ShellOption Long id) {
        boolean deleted = authorService.deleteAuthor(id);
        return deleted ? "Author deleted" : "Author not found";
    }
}