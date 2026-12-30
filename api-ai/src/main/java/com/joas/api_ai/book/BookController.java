package com.joas.api_ai.book;

import com.joas.api_ai.book.model.AuthorBooks;
import com.joas.api_ai.book.model.CoverBook;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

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

    @PostMapping("/identify-cover")
    CoverBook identifyCover(@RequestParam("file") MultipartFile file) throws IOException {
        return bookService.identifyCover(file.getBytes());
    }
}
