package com.joas.api_ai;

import com.joas.api_ai.book.model.AuthorBooks;
import org.junit.jupiter.api.Test;
import org.springframework.ai.converter.BeanOutputConverter;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class BookSchemaTest {

    @Test
    void descriptionsReachTheModel() {
        String format = new BeanOutputConverter<>(AuthorBooks.class).getFormat();
        System.out.println(format);
        assertThat(format).contains("Ano da primeira publicação");
    }
}
