package com.joas.api_ai.trip.model;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import java.math.BigDecimal;

public record ParsedTrip(
        @JsonPropertyDescription("Cidade de saída. Vazio se não foi dita")
        String origin,

        @JsonPropertyDescription("Cidade de destino. Vazio se não foi dita")
        String destination,

        @JsonPropertyDescription("Primeiro dia, no formato yyyy-MM-dd. Vazio se não foi dito")
        String startDate,

        @JsonPropertyDescription("Duração em dias. 0 se não foi dita")
        int days,

        @JsonPropertyDescription("Número de viajantes. 0 se não foi dito")
        int travelers,

        @JsonPropertyDescription("Orçamento total. 0 se não foi dito")
        BigDecimal budget,

        @JsonPropertyDescription("Moeda do orçamento, em código ISO, como BRL ou USD. Vazio se não foi dita")
        String currency,

        @JsonPropertyDescription("Interesses do viajante. Vazio se não foram ditos")
        String interests
) {
}
