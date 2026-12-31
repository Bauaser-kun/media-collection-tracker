package com.mediacollectiontracker.application;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.Clock;
import java.time.Instant;
import java.util.Objects;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mediacollectiontracker.provider.mal.MalSeasonResolver;
import com.mediacollectiontracker.provider.mal.MalSeasonalAnimeService;
import com.mediacollectiontracker.provider.mal.SeasonalPeriod;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Fetches the current MAL season into a local snapshot without applying it to a collection.
 */
@Service
public class SeasonalAnimeSnapshotService {

    private final MalSeasonalAnimeService malSeasonalAnimeService;
    private final MalSeasonResolver seasonResolver;
    private final Clock clock;
    private final ObjectMapper objectMapper;
    private final Path snapshotPath;

    public SeasonalAnimeSnapshotService(
            MalSeasonalAnimeService malSeasonalAnimeService,
            MalSeasonResolver seasonResolver,
            Clock clock,
            ObjectMapper objectMapper,
            @Value("${seasonal.snapshot.path}") Path snapshotPath) {
        this.malSeasonalAnimeService = Objects.requireNonNull(malSeasonalAnimeService);
        this.seasonResolver = Objects.requireNonNull(seasonResolver);
        this.clock = Objects.requireNonNull(clock);
        this.objectMapper = Objects.requireNonNull(objectMapper);
        this.snapshotPath = Objects.requireNonNull(snapshotPath).toAbsolutePath().normalize();
    }

    public SeasonalAnimeSnapshot fetchAndSaveCurrentSeason() {
        Instant capturedAt = clock.instant();
        SeasonalPeriod season = seasonResolver.currentSeason();
        SeasonalAnimeSnapshot snapshot = new SeasonalAnimeSnapshot(
                season.year(),
                season.season().malValue(),
                capturedAt,
                malSeasonalAnimeService.fetchSeason(season));
        writeSnapshot(snapshot);
        return snapshot;
    }

    private void writeSnapshot(SeasonalAnimeSnapshot snapshot) {
        Path temporaryFile = null;
        try {
            byte[] json = objectMapper.writeValueAsBytes(snapshot);
            Files.createDirectories(snapshotPath.getParent());
            temporaryFile = Files.createTempFile(snapshotPath.getParent(), "seasonal-snapshot-", ".tmp");
            Files.write(
                    temporaryFile,
                    json,
                    StandardOpenOption.WRITE,
                    StandardOpenOption.TRUNCATE_EXISTING);
            Files.move(
                    temporaryFile,
                    snapshotPath,
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException exception) {
            if (temporaryFile != null) {
                try {
                    Files.deleteIfExists(temporaryFile);
                } catch (IOException cleanupException) {
                    exception.addSuppressed(cleanupException);
                }
            }
            throw new UncheckedIOException("Could not save MAL seasonal snapshot to " + snapshotPath, exception);
        }
    }
}
