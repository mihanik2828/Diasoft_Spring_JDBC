package ru.diasoft.shell;

import ru.diasoft.model.Comment;
import ru.diasoft.service.BookService;
import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;
import org.springframework.shell.standard.ShellOption;
import ru.diasoft.model.Book;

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
        List<Book> books = bookService.getAllBooks();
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

    @ShellMethod(key = "get-book", value = "Get book by id with comments")
    public String getBook(@ShellOption Long id) {
        Optional<Book> bookOpt = bookService.getBookWithComments(id);
        if (bookOpt.isEmpty()) {
            return "Book not found";
        }

        Book book = bookOpt.get();
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Book: [%d] %s\n", book.getId(), book.getTitle()));
        sb.append(String.format("Author: %s\n", book.getAuthor().getName()));
        sb.append(String.format("Genre: %s\n", book.getGenre().getName()));
        sb.append("Comments:\n");

        if (book.getComments().isEmpty()) {
            sb.append("  No comments yet\n");
        } else {
            for (Comment comment : book.getComments()) {
                sb.append(String.format("  [%d] %s (at %s)\n",
                        comment.getId(),
                        comment.getText(),
                        comment.getCreatedAt()));
            }
        }
        return sb.toString();
    }

    @ShellMethod(key = "add-book", value = "Add a new book: add-book --title TITLE --author-id ID --genre-id ID")
    public String addBook(@ShellOption String title,
                          @ShellOption Long authorId,
                          @ShellOption Long genreId) {
        try {
            Book book = bookService.createBook(title, authorId, genreId);
            return String.format("Book created with id %d", book.getId());
        } catch (IllegalArgumentException e) {
            return "Error: " + e.getMessage();
        }
    }

    @ShellMethod(key = "update-book", value = "Update book: update-book --id ID --title TITLE --author-id ID --genre-id ID")
    public String updateBook(@ShellOption Long id,
                             @ShellOption String title,
                             @ShellOption(defaultValue = ShellOption.NULL) Long authorId,
                             @ShellOption(defaultValue = ShellOption.NULL) Long genreId) {
        Optional<Book> updated = bookService.updateBook(id, title, authorId, genreId);
        return updated.map(b -> "Book updated").orElse("Book not found");
    }

    @ShellMethod(key = "delete-book", value = "Delete book by id")
    public String deleteBook(@ShellOption Long id) {
        boolean deleted = bookService.deleteBook(id);
        return deleted ? "Book deleted" : "Book not found";
    }

    // Команды для комментариев
    @ShellMethod(key = "add-comment", value = "Add comment to book: add-comment --book-id ID --text TEXT")
    public String addComment(@ShellOption Long bookId, @ShellOption String text) {
        try {
            Comment comment = bookService.addComment(bookId, text);
            return String.format("Comment added with id %d", comment.getId());
        } catch (IllegalArgumentException e) {
            return "Error: " + e.getMessage();
        }
    }

    @ShellMethod(key = "list-comments", value = "Show comments for book: list-comments --book-id ID")
    public String listComments(@ShellOption Long bookId) {
        List<Comment> comments = bookService.getCommentsByBookId(bookId);
        if (comments.isEmpty()) {
            return "No comments found";
        }
        StringBuilder sb = new StringBuilder();
        for (Comment comment : comments) {
            sb.append(String.format("[%d] %s (at %s)\n",
                    comment.getId(),
                    comment.getText(),
                    comment.getCreatedAt()));
        }
        return sb.toString();
    }

    @ShellMethod(key = "update-comment", value = "Update comment: update-comment --id ID --text TEXT")
    public String updateComment(@ShellOption Long id, @ShellOption String text) {
        Optional<Comment> updated = bookService.updateComment(id, text);
        return updated.map(c -> "Comment updated").orElse("Comment not found");
    }

    @ShellMethod(key = "delete-comment", value = "Delete comment by id")
    public String deleteComment(@ShellOption Long id) {
        boolean deleted = bookService.deleteComment(id);
        return deleted ? "Comment deleted" : "Comment not found";
    }
}