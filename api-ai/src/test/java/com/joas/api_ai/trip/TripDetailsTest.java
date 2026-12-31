package com.joas.api_ai.trip;

import com.joas.api_ai.trip.exception.TripException;
import com.joas.api_ai.trip.model.ParsedTrip;
import com.joas.api_ai.trip.model.TripDetails;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class TripDetailsTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 30);

    private static ParsedTrip trip(String destination, String startDate, int days) {
        return new ParsedTrip("", destination, startDate, days, 0, BigDecimal.ZERO, "", "");
    }

    @Test
    void countsTheFirstDay() {
        TripDetails details = TripDetails.from(trip("Lisboa", "2027-01-10", 5), TODAY);
        assertThat(details.endDate()).isEqualTo("2027-01-14");
        assertThat(details.dates()).hasSize(5);
        assertThat(details.nights()).isEqualTo(4);
    }

    @Test
    void fillsWhatWasNotSaid() {
        TripDetails details = TripDetails.from(trip("Lisboa", "", 0), TODAY);
        assertThat(details.startDate()).isEqualTo("2027-01-30");
        assertThat(details.dates()).hasSize(5);
        assertThat(details.travelers()).isEqualTo(1);
        assertThat(details.currency()).isEqualTo("BRL");
        assertThat(details.budget()).isNull();
    }

    @Test
    void ignoresPastDatesAndLongTrips() {
        TripDetails details = TripDetails.from(trip("Lisboa", "2020-01-01", 30), TODAY);
        assertThat(details.startDate()).isEqualTo("2027-01-30");
        assertThat(details.dates()).hasSize(10);
    }

    @Test
    void needsADestination() {
        assertThatThrownBy(() -> TripDetails.from(trip(" ", "", 0), TODAY)).isInstanceOf(TripException.class);
    }
}
