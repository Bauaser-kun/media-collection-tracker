package com.mediacollectiontracker.provider.mal;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.net.URI;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

class MalSeasonalAnimePaginationLimitTest {

    private static final String API_BASE_URL = "https://api.myanimelist.net/v2";

    @Test
    void failsClearlyWhenAnotherPageExistsAfterTheConfiguredMaximum() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        RestClient client = builder.baseUrl(API_BASE_URL).build();
        MalSeasonalAnimeService service = new MalSeasonalAnimeService(
                client,
                new MalSeasonResolver(Clock.fixed(Instant.parse("2026-12-18T12:00:00Z"), ZoneOffset.UTC)));

        for (int pageIndex = 0; pageIndex < MalSeasonalAnimeService.MAX_PAGES_PER_FETCH; pageIndex++) {
            int expectedOffset = pageIndex;
            server.expect(request -> assertOffset(request.getURI(), expectedOffset))
                    .andRespond(withSuccess(pageWithNextPage(expectedOffset + 1), APPLICATION_JSON));
        }

        IllegalStateException failure = assertThrows(
                IllegalStateException.class,
                service::fetchCurrentSeason);

        assertTrue(failure.getMessage().contains(
                "maximum of " + MalSeasonalAnimeService.MAX_PAGES_PER_FETCH + " pages"));
        assertTrue(failure.getMessage().contains("incomplete results"));
        server.verify();
    }

    private static String pageWithNextPage(int nextOffset) {
        return """
                {
                  "data": [{"node": {"id": %d, "title": "Anime %d"}}],
                  "paging": {"next": "https://api.myanimelist.net/v2/anime/season/2026/fall?offset=%d"}
                }
                """.formatted(nextOffset, nextOffset, nextOffset);
    }

    private static void assertOffset(URI uri, int expectedOffset) {
        assertEquals("/v2/anime/season/2026/fall", uri.getPath());
        var query = UriComponentsBuilder.fromUri(uri).build().getQueryParams();
        assertEquals(Integer.toString(expectedOffset), query.getFirst("offset"));
    }
}
