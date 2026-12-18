package com.mediacollectiontracker.provider.mal;

import java.time.Clock;
import java.time.ZonedDateTime;

import org.springframework.stereotype.Component;

@Component
public class MalSeasonResolver {

    private final Clock clock;

    public MalSeasonResolver(Clock clock) {
        this.clock = clock;
    }

    public SeasonalPeriod currentSeason() {
        ZonedDateTime polandNow = ZonedDateTime.now(clock.withZone(MalApiConfiguration.POLAND_ZONE));
        int month = polandNow.getMonthValue();

        AnimeSeason season;
        if (month <= 3) {
            season = AnimeSeason.WINTER;
        } else if (month <= 6) {
            season = AnimeSeason.SPRING;
        } else if (month <= 9) {
            season = AnimeSeason.SUMMER;
        } else {
            season = AnimeSeason.FALL;
        }

        return new SeasonalPeriod(polandNow.getYear(), season);
    }
}
