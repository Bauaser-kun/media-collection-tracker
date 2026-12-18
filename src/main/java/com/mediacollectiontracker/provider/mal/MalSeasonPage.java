package com.mediacollectiontracker.provider.mal;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MalSeasonPage(
        List<SeasonalAnimeItem> data,
        Paging paging) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SeasonalAnimeItem(MalAnime node) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Paging(
            String previous,
            String next) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record MalAnime(
            Long id,
            String title,
            @JsonProperty("main_picture") Picture mainPicture,
            @JsonProperty("alternative_titles") AlternativeTitles alternativeTitles,
            @JsonProperty("start_date") String startDate,
            @JsonProperty("end_date") String endDate,
            @JsonProperty("media_type") String mediaType,
            String status,
            @JsonProperty("num_episodes") Integer numberOfEpisodes,
            @JsonProperty("start_season") StartSeason startSeason,
            Broadcast broadcast,
            String source,
            List<Genre> genres,
            List<Studio> studios) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Picture(String medium, String large) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record AlternativeTitles(
            List<String> synonyms,
            String en,
            String ja) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record StartSeason(Integer year, String season) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Broadcast(
            @JsonProperty("day_of_the_week") String dayOfTheWeek,
            @JsonProperty("start_time") String startTime) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Genre(Long id, String name) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Studio(Long id, String name) {
    }
}
