package com.mediacollectiontracker.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.mediacollectiontracker.provider.mal.AnimeSeason;
import com.mediacollectiontracker.provider.mal.MalSeasonPage.MalAnime;
import com.mediacollectiontracker.provider.mal.MalSeasonResolver;
import com.mediacollectiontracker.provider.mal.MalSeasonalAnimeService;
import com.mediacollectiontracker.provider.mal.SeasonalPeriod;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SeasonalAnimeSnapshotServiceTest {

    private static final Instant CAPTURE_TIME = Instant.parse("2026-12-18T12:00:00Z");
    private static final SeasonalPeriod CURRENT_SEASON = new SeasonalPeriod(2026, AnimeSeason.FALL);

    @Test
    void savesCurrentSeasonContextAndFetchedAnimeAsJson(@TempDir Path temporaryDirectory) throws IOException {
        MalSeasonalAnimeService malService = mock(MalSeasonalAnimeService.class);
        MalAnime anime = new MalAnime(123L, "Example", null, null, "2026-10-01", null,
                "tv", "currently_airing", 12, null, null, "manga", List.of(), List.of());
        when(malService.fetchSeason(CURRENT_SEASON)).thenReturn(List.of(anime));
        Path snapshotPath = temporaryDirectory.resolve("nested/current-season.json");
        Files.createDirectories(snapshotPath.getParent());
        Files.writeString(snapshotPath, "previous snapshot");
        SeasonalAnimeSnapshotService service = service(malService, snapshotPath);

        SeasonalAnimeSnapshot result = service.fetchAndSaveCurrentSeason();

        assertEquals(2026, result.year());
        assertEquals("fall", result.season());
        assertEquals(CAPTURE_TIME, result.capturedAt());
        assertEquals(List.of(anime), result.anime());
        var savedJson = new ObjectMapper().readTree(snapshotPath.toFile());
        assertEquals(2026, savedJson.get("year").asInt());
        assertEquals("fall", savedJson.get("season").asText());
        assertEquals(CAPTURE_TIME.toString(), savedJson.get("capturedAt").asText());
        assertEquals(123L, savedJson.get("anime").get(0).get("id").asLong());
        assertEquals("Example", savedJson.get("anime").get(0).get("title").asText());
        verify(malService).fetchSeason(CURRENT_SEASON);
    }

    @Test
    void leavesExistingSnapshotUntouchedWhenReplacingItFails(@TempDir Path temporaryDirectory) throws IOException {
        MalSeasonalAnimeService malService = mock(MalSeasonalAnimeService.class);
        when(malService.fetchSeason(CURRENT_SEASON)).thenReturn(List.of());
        Path snapshotPath = Files.createDirectory(temporaryDirectory.resolve("current-season.json"));
        Path sentinel = snapshotPath.resolve("keep.txt");
        Files.writeString(sentinel, "existing data");
        SeasonalAnimeSnapshotService service = service(malService, snapshotPath);

        UncheckedIOException failure = assertThrows(
                UncheckedIOException.class,
                service::fetchAndSaveCurrentSeason);

        assertTrue(failure.getMessage().contains(snapshotPath.toString()));
        assertTrue(Files.exists(sentinel));
        try (var files = Files.list(temporaryDirectory)) {
            assertEquals(1, files.count(), "temporary output should be removed after failure");
        }
    }

    @Test
    void propagatesUpstreamFailureWithoutWritingAnEmptySnapshot(@TempDir Path temporaryDirectory) {
        MalSeasonalAnimeService malService = mock(MalSeasonalAnimeService.class);
        when(malService.fetchSeason(CURRENT_SEASON)).thenThrow(new IllegalStateException("upstream unavailable"));
        Path snapshotPath = temporaryDirectory.resolve("current-season.json");
        SeasonalAnimeSnapshotService service = service(malService, snapshotPath);

        IllegalStateException failure = assertThrows(
                IllegalStateException.class,
                service::fetchAndSaveCurrentSeason);

        assertEquals("upstream unavailable", failure.getMessage());
        assertTrue(Files.notExists(snapshotPath));
    }

    private static SeasonalAnimeSnapshotService service(
            MalSeasonalAnimeService malService,
            Path snapshotPath) {
        Clock clock = Clock.fixed(CAPTURE_TIME, ZoneOffset.UTC);
        return new SeasonalAnimeSnapshotService(
                malService,
                new MalSeasonResolver(clock),
                clock,
                new ObjectMapper()
                        .registerModule(new JavaTimeModule())
                        .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS),
                snapshotPath);
    }
}
