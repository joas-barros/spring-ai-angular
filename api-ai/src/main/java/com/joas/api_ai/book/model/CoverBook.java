package com.joas.api_ai.book.model;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

public record CoverBook(
        @JsonPropertyDescription("true só se a foto mostra um livro e dá para saber qual é")
        boolean bookFound,
        @JsonPropertyDescription("Título como está na capa. Vazio se não houver livro")
        String title,
        @JsonPropertyDescription("Autor. Vazio se não souber")
        String author,
        @JsonPropertyDescription("ISBN copiado da foto. Vazio se não estiver legível nela")
        String isbn,
        @JsonPropertyDescription("Do que trata o livro, em até duas frases. Vazio se não souber")
        String description
) {

    public static CoverBook notFound() {
        return new CoverBook(false, "", "", "", "");
    }

    public CoverBook withIsbn(String newIsbn) {
        return new CoverBook(bookFound, title, author, newIsbn, description);
    }
}
