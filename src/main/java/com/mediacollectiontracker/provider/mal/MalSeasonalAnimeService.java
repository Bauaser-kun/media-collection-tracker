package com.mediacollectiontracker.provider.mal;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.mediacollectiontracker.provider.mal.MalSeasonPage.MalAnime;
import com.mediacollectiontracker.provider.mal.MalSeasonPage.SeasonalAnimeItem;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriBuilder;

@Service
public class MalSeasonalAnimeService {

    static final int PAGE_SIZE = 500;
    /** Ten requests allow up to 5,000 entries at MAL's documented page-size maximum. */
    static final int MAX_PAGES_PER_FETCH = 10;
    static final String ANIME_FIELDS = String.join(",",
            "id", "title", "main_picture", "alternative_titles", "start_date", "end_date",
            "media_type", "status", "num_episodes", "start_season", "broadcast", "source",
            "genres", "studios");

    private final RestClient restClient;
    private final MalSeasonResolver seasonResolver;

    public MalSeasonalAnimeService(RestClient malRestClient, MalSeasonResolver seasonResolver) {
        this.restClient = malRestClient;
        this.seasonResolver = seasonResolver;
    }

    public List<MalAnime> fetchCurrentSeason() {
        return fetchSeason(seasonResolver.currentSeason());
    }

    public List<MalAnime> fetchSeason(SeasonalPeriod period) {
        Objects.requireNonNull(period, "Seasonal period is required.");

        List<MalAnime> anime = new ArrayList<>();
        int offset = 0;
        int pagesFetched = 0;
        boolean hasNextPage;

        do {
            MalSeasonPage page = fetchPage(period, offset);
            pagesFetched++;
            if (page == null || page.data() == null || page.paging() == null) {
                throw new IllegalStateException("MAL returned a seasonal page without data or pagination.");
            }

            for (SeasonalAnimeItem item : page.data()) {
                if (item == null || item.node() == null || item.node().id() == null || item.node().title() == null) {
                    throw new IllegalStateException("MAL returned a seasonal anime entry without its ID or title.");
                }
                anime.add(item.node());
            }

            hasNextPage = page.paging().next() != null && !page.paging().next().isBlank();
            if (hasNextPage) {
                if (pagesFetched >= MAX_PAGES_PER_FETCH) {
                    throw new IllegalStateException(
                            "MAL seasonal data exceeds the maximum of " + MAX_PAGES_PER_FETCH
                                    + " pages; refusing to return incomplete results.");
                }
                if (page.data().isEmpty()) {
                    throw new IllegalStateException("MAL indicated another page but returned no seasonal anime.");
                }
                offset = Math.addExact(offset, page.data().size());
            }
        } while (hasNextPage);

        return List.copyOf(anime);
    }

    private MalSeasonPage fetchPage(SeasonalPeriod period, int offset) {
        return restClient.get()
                .uri(uriBuilder -> seasonPageUri(uriBuilder, period, offset))
                .retrieve()
                .body(MalSeasonPage.class);
    }

    private java.net.URI seasonPageUri(UriBuilder uriBuilder, SeasonalPeriod period, int offset) {
        return uriBuilder
                .path("/anime/season/{year}/{season}")
                .queryParam("limit", PAGE_SIZE)
                .queryParam("offset", offset)
                .queryParam("fields", ANIME_FIELDS)
                .build(period.year(), period.season().malValue());
    }
}
