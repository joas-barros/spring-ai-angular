package com.joas.api_ai.book;

import com.joas.api_ai.book.model.AuthorBooks;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/by-author")
    AuthorBooks findByAuthor(@RequestParam @NotBlank @Size(max = 100) String author) {
        return bookService.findByAuthor(author);
    }
}
