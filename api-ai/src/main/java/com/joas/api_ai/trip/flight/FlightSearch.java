package com.joas.api_ai.trip.flight;

import com.joas.api_ai.trip.exception.TripException;
import com.joas.api_ai.trip.model.TripDetails;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

@Service
public class FlightSearch {

    private static final List<String> AIRLINES = List.of("SpringFly", "Aurora Air", "Meridian");

    public TripFlight cheapest(TripDetails trip) {
        if (trip.origin().isBlank()) {
            throw new TripException("Diga de onde você sai para eu procurar voos.");
        }
        return IntStream.range(0, AIRLINES.size())
                .mapToObj(i -> option(trip, i))
                .min(Comparator.comparing(TripFlight::pricePerPerson))
                .orElseThrow();
    }

    private TripFlight option(TripDetails trip, int i) {
        String airline = AIRLINES.get(i);
        int seed = Math.floorMod((trip.origin() + trip.destination() + trip.startDate() + airline).hashCode(), 10_000);
        BigDecimal price = BigDecimal.valueOf(300 + seed % 700);

        return new TripFlight(
                airline,
                airline.substring(0, 2).toUpperCase() + (100 + seed % 900),
                trip.origin(),
                trip.destination(),
                trip.startDate(),
                trip.endDate(),
                price,
                price.multiply(BigDecimal.valueOf(trip.travelers())),
                "USD"
        );
    }
}
