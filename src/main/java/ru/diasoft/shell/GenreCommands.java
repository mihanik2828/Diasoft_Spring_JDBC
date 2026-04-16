package ru.diasoft.shell;

import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;
import org.springframework.shell.standard.ShellOption;
import ru.diasoft.model.Genre;
import ru.diasoft.service.GenreService;

import java.util.List;
import java.util.Optional;

@ShellComponent
public class GenreCommands {
    private final GenreService genreService;

    public GenreCommands(GenreService genreService) {
        this.genreService = genreService;
    }

    @ShellMethod(key = "list-genres", value = "Show all genres")
    public String listGenres() {
        List<Genre> genres = genreService.getAllGenres();
        if (genres.isEmpty()) {
            return "No genres found";
        }
        StringBuilder sb = new StringBuilder();
        for (Genre genre : genres) {
            sb.append(String.format("[%d] %s\n", genre.getId(), genre.getName()));
        }
        return sb.toString();
    }

    @ShellMethod(key = "get-genre", value = "Get genre by id")
    public String getGenre(@ShellOption Long id) {
        Optional<Genre> genreOpt = genreService.getGenreById(id);
        return genreOpt.map(genre -> String.format("[%d] %s", genre.getId(), genre.getName()))
                .orElse("Genre not found");
    }

    @ShellMethod(key = "add-genre", value = "Add a new genre: add-genre --name NAME")
    public String addGenre(@ShellOption String name) {
        Genre genre = genreService.createGenre(name);
        return String.format("Genre created with id %d", genre.getId());
    }

    @ShellMethod(key = "update-genre", value = "Update genre name: update-genre --id ID --name NAME")
    public String updateGenre(@ShellOption Long id, @ShellOption String name) {
        Optional<Genre> updated = genreService.updateGenre(id, name);
        return updated.map(g -> "Genre updated").orElse("Genre not found");
    }

    @ShellMethod(key = "delete-genre", value = "Delete genre by id")
    public String deleteGenre(@ShellOption Long id) {
        boolean deleted = genreService.deleteGenre(id);
        return deleted ? "Genre deleted" : "Genre not found";
    }
}