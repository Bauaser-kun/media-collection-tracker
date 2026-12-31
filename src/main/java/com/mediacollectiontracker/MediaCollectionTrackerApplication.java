package com.mediacollectiontracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.mediacollectiontracker.application.SeasonalAnimeSnapshotService;

@SpringBootApplication
public class MediaCollectionTrackerApplication {

    public static void main(String[] args) {
//      SpringApplication.run(MediaCollectionTrackerApplication.class, args);

        SeasonalAnimeSnapshotService snapshotService = SpringApplication
                .run(MediaCollectionTrackerApplication.class, args)
                .getBean(SeasonalAnimeSnapshotService.class);

        snapshotService.fetchAndSaveCurrentSeason();
    }
}
