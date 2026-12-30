package com.joas.api_ai.book;

import java.util.Optional;

public final class Isbn {

    private Isbn() {
    }

    /** Devolve só os dígitos quando o ISBN é válido. */
    public static Optional<String> validate(String text) {
        if (text == null) {
            return Optional.empty();
        }
        String isbn = text.toUpperCase()
                .replaceFirst("ISBN(-1[03])?", "")
                .replaceAll("[^0-9X]", "");
        return isIsbn13(isbn) || isIsbn10(isbn) ? Optional.of(isbn) : Optional.empty();
    }

    private static boolean isIsbn13(String isbn) {
        if (!isbn.matches("97[89]\\d{10}")) {
            return false;
        }
        int sum = 0;
        for (int i = 0; i < 13; i++) {
            sum += digit(isbn, i) * (i % 2 == 0 ? 1 : 3);
        }
        return sum % 10 == 0;
    }

    private static boolean isIsbn10(String isbn) {
        if (!isbn.matches("\\d{9}[0-9X]")) {
            return false;
        }
        int sum = 0;
        for (int i = 0; i < 10; i++) {
            sum += digit(isbn, i) * (10 - i);
        }
        return sum % 11 == 0;
    }

    private static int digit(String isbn, int i) {
        return isbn.charAt(i) == 'X' ? 10 : isbn.charAt(i) - '0';
    }
}
