package com.joas.api_ai.book.model;

import java.util.List;

public record AuthorBooks(
        String author,
        List<Book> books
) {
}
