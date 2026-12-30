package com.joas.api_ai;

import com.joas.api_ai.book.Isbn;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class IsbnTest {

    @Test
    void acceptsValidNumbersAndKeepsOnlyTheDigits() {
        assertThat(Isbn.validate("978-0-306-40615-7")).contains("9780306406157");
        assertThat(Isbn.validate("ISBN-13: 978-0-306-40615-7")).contains("9780306406157");
        assertThat(Isbn.validate("0-8044-2957-X")).contains("080442957X");
    }

    @Test
    void rejectsWrongCheckDigitAndOtherTexts() {
        assertThat(Isbn.validate("978-0-306-40615-8")).isEmpty();
        assertThat(Isbn.validate("1234567890123")).isEmpty();
        assertThat(Isbn.validate("não visível")).isEmpty();
        assertThat(Isbn.validate("")).isEmpty();
        assertThat(Isbn.validate(null)).isEmpty();
    }
}
