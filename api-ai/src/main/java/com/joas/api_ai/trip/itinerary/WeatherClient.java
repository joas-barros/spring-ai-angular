package com.joas.api_ai.trip.itinerary;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;

@Component
public class WeatherClient {

    private static final Logger log = LoggerFactory.getLogger(WeatherClient.class);
    private static final int LAST_FORECAST_DAY = 15; // hoje e mais 15 dias

    private final RestClient geocoding = restClient("https://geocoding-api.open-meteo.com");
    private final RestClient forecast = restClient("https://api.open-meteo.com");

    public List<DailyForecast> forecast(String city, LocalDate start, LocalDate end) {
        LocalDate limit = LocalDate.now().plusDays(LAST_FORECAST_DAY);
        if (start.isAfter(limit)) {
            return List.of();
        }
        try {
            Place place = findPlace(city);
            return place == null ? List.of() : fetch(place, start, end.isAfter(limit) ? limit : end);
        } catch (RestClientException e) {
            log.warn("Sem previsão para {}", city, e);
            return List.of();
        }
    }

    private Place findPlace(String city) {
        GeocodingResponse response = geocoding.get()
                .uri("/v1/search?name={city}&count=1&language=pt", city)
                .retrieve()
                .body(GeocodingResponse.class);
        return response == null || response.results() == null || response.results().isEmpty()
                ? null
                : response.results().getFirst();
    }

    private List<DailyForecast> fetch(Place place, LocalDate start, LocalDate end) {
        ForecastResponse response = forecast.get()
                .uri("/v1/forecast?latitude={lat}&longitude={lon}&start_date={start}&end_date={end}"
                                + "&daily=temperature_2m_min,temperature_2m_max,weather_code&timezone=auto",
                        place.latitude(), place.longitude(), start, end)
                .retrieve()
                .body(ForecastResponse.class);
        if (response == null || response.daily() == null) {
            return List.of();
        }
        Daily daily = response.daily();
        return IntStream.range(0, daily.time().size())
                .filter(i -> daily.min().get(i) != null && daily.max().get(i) != null && daily.code().get(i) != null)
                .mapToObj(i -> new DailyForecast(
                        daily.time().get(i),
                        Math.round(daily.min().get(i)),
                        Math.round(daily.max().get(i)),
                        condition(daily.code().get(i))))
                .toList();
    }

    // Códigos da OMM, agrupados
    static String condition(int code) {
        return switch (code) {
            case 0 -> "céu limpo";
            case 1, 2 -> "poucas nuvens";
            case 3 -> "nublado";
            case 45, 48 -> "neblina";
            case 51, 53, 55, 56, 57 -> "garoa";
            case 61, 63, 65, 66, 67 -> "chuva";
            case 71, 73, 75, 77 -> "neve";
            case 80, 81, 82 -> "pancadas de chuva";
            case 85, 86 -> "pancadas de neve";
            case 95, 96, 97, 99 -> "trovoadas";
            default -> "tempo indefinido";
        };
    }

    private static RestClient restClient(String baseUrl) {
        var requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(5));
        requestFactory.setReadTimeout(Duration.ofSeconds(10));
        return RestClient.builder().baseUrl(baseUrl).requestFactory(requestFactory).build();
    }

    // Só os campos usados. O resto da resposta é ignorado.
    record GeocodingResponse(List<Place> results) {
    }

    record Place(double latitude, double longitude) {
    }

    record ForecastResponse(Daily daily) {
    }

    record Daily(
            List<LocalDate> time,
            @JsonProperty("temperature_2m_min") List<Double> min,
            @JsonProperty("temperature_2m_max") List<Double> max,
            @JsonProperty("weather_code") List<Integer> code
    ) {
    }
}
