package com.joas.api_ai.book.model;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

public record Book(
        @JsonPropertyDescription("Título em português, ou o original se não houver tradução")
        String title,

        @JsonPropertyDescription("Ano da primeira publicação")
        int year,

        @JsonPropertyDescription("Do que trata o livro, em uma frase")
        String description
) {
}
