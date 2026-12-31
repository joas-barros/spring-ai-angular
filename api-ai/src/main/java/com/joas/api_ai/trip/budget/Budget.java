package com.joas.api_ai.trip.budget;

import java.math.BigDecimal;

public record Budget(
        String currency,
        BigDecimal flight, // null quando o voo falhou
        BigDecimal lodging,
        BigDecimal food,
        BigDecimal activities,
        BigDecimal total,
        BigDecimal remaining, // null sem orçamento informado; negativo quando estoura
        String tip
) {
}
