package com.joas.api_ai.trip.budget;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import java.math.BigDecimal;

public record CostEstimate(
        @JsonPropertyDescription("Uma noite em quarto duplo de hotel simples, em USD")
        BigDecimal roomPerNight,

        @JsonPropertyDescription("Alimentação de uma pessoa por dia, em USD")
        BigDecimal foodPerDay,

        @JsonPropertyDescription("Passeios e transporte local de uma pessoa por dia, em USD")
        BigDecimal activitiesPerDay,

        @JsonPropertyDescription("Uma dica para economizar neste destino, em uma frase em português, sem valores")
        String tip
) {
}
