package com.joas.api_ai.trip.budget;

import com.joas.api_ai.trip.exception.TripException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

@Component
public class CurrencyConverter {

    private static final Map<String, BigDecimal> PER_DOLLAR = Map.of(
            "USD", new BigDecimal("1"),
            "BRL", new BigDecimal("5.60"),
            "EUR", new BigDecimal("0.92"),
            "GBP", new BigDecimal("0.79"),
            "JPY", new BigDecimal("156")
    );

    public BigDecimal fromDollars(BigDecimal amount, String currency) {
        BigDecimal rate = PER_DOLLAR.get(currency);
        if (rate == null) {
            throw new TripException("Não sei converter para " + currency + ". Use " +
                    String.join(", ", PER_DOLLAR.keySet().stream().sorted().toList()) + ".");
        }
        return amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }
}
