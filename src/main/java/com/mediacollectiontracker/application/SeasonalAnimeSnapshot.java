package com.mediacollectiontracker.application;

import java.time.Instant;
import java.util.List;

import com.mediacollectiontracker.provider.mal.MalSeasonPage.MalAnime;

public record SeasonalAnimeSnapshot(
        int year,
        String season,
        Instant capturedAt,
        List<MalAnime> anime) {

    public SeasonalAnimeSnapshot {
        anime = List.copyOf(anime);
    }
}
