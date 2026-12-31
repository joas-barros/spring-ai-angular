package com.joas.api_ai.trip.budget;

import com.joas.api_ai.trip.exception.TripException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class CurrencyConverter {

    private static final Logger log = LoggerFactory.getLogger(CurrencyConverter.class);
    private static final Duration MAX_AGE = Duration.ofHours(6);

    private final RestClient restClient = restClient();
    private final Map<String, CachedRate> cache = new ConcurrentHashMap<>();

    public BigDecimal fromDollars(BigDecimal amount, String currency) {
        return amount.multiply(rate(currency)).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal rate(String currency) {
        if (currency.equals("USD")) {
            return BigDecimal.ONE;
        }
        CachedRate cached = cache.get(currency);
        if (cached != null && cached.fetchedAt().isAfter(Instant.now().minus(MAX_AGE))) {
            return cached.rate();
        }
        try {
            BigDecimal rate = fetch(currency);
            cache.put(currency, new CachedRate(rate, Instant.now()));
            return rate;
        } catch (HttpClientErrorException.NotFound | HttpClientErrorException.UnprocessableContent e) {
            throw new TripException("Não conheço a moeda " + currency + ".");
        } catch (RestClientException e) {
            log.warn("Sem cotação nova para {}", currency, e);
            if (cached != null) {
                return cached.rate(); // melhor uma cotação antiga do que nenhuma
            }
            throw new TripException("Não consegui consultar a cotação agora. Tente de novo mais tarde.");
        }
    }

    private BigDecimal fetch(String currency) {
        RateResponse response = restClient.get()
                .uri("/v2/rate/USD/{currency}", currency)
                .retrieve()
                .body(RateResponse.class);
        if (response == null || response.rate() == null) {
            throw new RestClientException("Resposta sem cotação");
        }
        return response.rate();
    }

    private static RestClient restClient() {
        var requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(5));
        requestFactory.setReadTimeout(Duration.ofSeconds(10));
        return RestClient.builder().baseUrl("https://api.frankfurter.dev").requestFactory(requestFactory).build();
    }

    private record RateResponse(BigDecimal rate) {
    }

    private record CachedRate(BigDecimal rate, Instant fetchedAt) {
    }
}
