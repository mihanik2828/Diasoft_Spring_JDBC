package ru.diasoft.shell;

import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;
import org.springframework.shell.standard.ShellOption;
import ru.diasoft.model.Book;
import ru.diasoft.service.BookService;

import java.util.List;
import java.util.Optional;

@ShellComponent
public class BookCommands {
    private final BookService bookService;

    public BookCommands(BookService bookService) {
        this.bookService = bookService;
    }

    @ShellMethod(key = "list-books", value = "Show all books")
    public String listBooks() {
        List<Book> books = bookService.getAllBooksWithDetails();
        if (books.isEmpty()) {
            return "No books found";
        }
        StringBuilder sb = new StringBuilder();
        for (Book book : books) {
            sb.append(String.format("[%d] %s by %s (%s)\n",
                    book.getId(),
                    book.getTitle(),
                    book.getAuthor() != null ? book.getAuthor().getName() : "Unknown",
                    book.getGenre() != null ? book.getGenre().getName() : "Unknown"));
        }
        return sb.toString();
    }

    @ShellMethod(key = "get-book", value = "Get book by id")
    public String getBook(@ShellOption Long id) {
        Optional<Book> bookOpt = bookService.getBookByIdWithDetails(id);
        return bookOpt.map(book -> String.format("[%d] %s by %s (%s)",
                        book.getId(),
                        book.getTitle(),
                        book.getAuthor() != null ? book.getAuthor().getName() : "Unknown",
                        book.getGenre() != null ? book.getGenre().getName() : "Unknown"))
                .orElse("Book not found");
    }

    @ShellMethod(key = "add-book", value = "Add a new book: add-book --title TITLE --author-id ID --genre-id ID")
    public String addBook(@ShellOption String title,
                          @ShellOption Long authorId,
                          @ShellOption Long genreId) {
        Book book = bookService.createBook(title, authorId, genreId);
        return String.format("Book created with id %d", book.getId());
    }

    @ShellMethod(key = "update-book", value = "Update book: update-book --id ID --title TITLE --author-id ID --genre-id ID")
    public String updateBook(@ShellOption Long id,
                             @ShellOption String title,
                             @ShellOption Long authorId,
                             @ShellOption Long genreId) {
        Optional<Book> updated = bookService.updateBook(id, title, authorId, genreId);
        return updated.map(b -> "Book updated").orElse("Book not found");
    }

    @ShellMethod(key = "delete-book", value = "Delete book by id")
    public String deleteBook(@ShellOption Long id) {
        boolean deleted = bookService.deleteBook(id);
        return deleted ? "Book deleted" : "Book not found";
    }
}