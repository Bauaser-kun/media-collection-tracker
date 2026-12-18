package com.mediacollectiontracker.provider.mal;

public record SeasonalPeriod(int year, AnimeSeason season) {

    public SeasonalPeriod {
        if (year < 1) {
            throw new IllegalArgumentException("Season year must be positive.");
        }
        if (season == null) {
            throw new IllegalArgumentException("Season is required.");
        }
    }
}
