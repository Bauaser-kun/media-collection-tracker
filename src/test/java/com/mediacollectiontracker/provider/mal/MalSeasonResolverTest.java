package com.mediacollectiontracker.provider.mal;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;

class MalSeasonResolverTest {

    private static final ZoneId WARSAW = ZoneId.of("Europe/Warsaw");

    @ParameterizedTest
    @CsvSource({
            "2026-03-31T23:59:59, 2026, WINTER",
            "2026-04-01T00:00:00, 2026, SPRING",
            "2026-06-30T23:59:59, 2026, SPRING",
            "2026-07-01T00:00:00, 2026, SUMMER",
            "2026-09-30T23:59:59, 2026, SUMMER",
            "2026-10-01T00:00:00, 2026, FALL",
            "2026-12-31T23:59:59, 2026, FALL",
            "2027-01-01T00:00:00, 2027, WINTER"
    })
    void resolvesSeasonAtPolishCalendarBoundaries(String localDateTime, int year, AnimeSeason season) {
        Instant instant = LocalDateTime.parse(localDateTime).atZone(WARSAW).toInstant();
        MalSeasonResolver resolver = resolverAt(instant);

        assertEquals(new SeasonalPeriod(year, season), resolver.currentSeason());
    }

    @Test
    void convertsClockInstantToPolandBeforeChoosingSeason() {
        MalSeasonResolver resolver = resolverAt(Instant.parse("2026-03-31T22:30:00Z"));

        assertEquals(new SeasonalPeriod(2026, AnimeSeason.SPRING), resolver.currentSeason());
    }

    @Test
    void decemberEighteenthUsesFallInsteadOfUpcomingWinter() {
        MalSeasonResolver resolver = resolverAt(Instant.parse("2026-12-18T12:00:00Z"));

        assertEquals(new SeasonalPeriod(2026, AnimeSeason.FALL), resolver.currentSeason());
    }

    private MalSeasonResolver resolverAt(Instant instant) {
        Clock clock = Clock.fixed(instant, ZoneOffset.UTC);
        return new MalSeasonResolver(clock);
    }
}
