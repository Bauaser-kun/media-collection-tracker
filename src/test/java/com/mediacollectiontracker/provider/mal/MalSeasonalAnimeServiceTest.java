package com.mediacollectiontracker.provider.mal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.net.URI;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import com.mediacollectiontracker.provider.mal.MalSeasonPage.MalAnime;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.ClientHttpRequest;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

class MalSeasonalAnimeServiceTest {

    private static final String API_BASE_URL = "https://api.myanimelist.net/v2";
    private static final String FIELDS = MalSeasonalAnimeService.ANIME_FIELDS;

    @Test
    void fetchesCurrentSeasonFromExplicitApiPathAndFollowsAllPages() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        RestClient client = builder.baseUrl(API_BASE_URL)
                .defaultHeader("X-MAL-CLIENT-ID", "test-client")
                .build();
        MalSeasonalAnimeService service = new MalSeasonalAnimeService(
                client,
                new MalSeasonResolver(Clock.fixed(Instant.parse("2026-12-18T12:00:00Z"), ZoneOffset.UTC)));

        server.expect(request -> assertSeasonRequest(request.getURI(), 0))
                .andExpect(method(GET))
                .andExpect(request -> assertClientId(request, "test-client"))
                .andRespond(withSuccess("""
                        {
                          "data": [{
                            "node": {
                              "id": 123,
                              "title": "Example",
                              "main_picture": {"medium": "https://img.example/medium.jpg", "large": "https://img.example/large.jpg"},
                              "alternative_titles": {"synonyms": ["Example Synonym"], "en": "Example", "ja": "例"},
                              "start_date": "2026-10-01",
                              "media_type": "tv",
                              "status": "currently_airing",
                              "num_episodes": 12,
                              "start_season": {"year": 2026, "season": "fall"},
                              "broadcast": {"day_of_the_week": "Friday", "start_time": "23:00"},
                              "source": "manga",
                              "genres": [{"id": 1, "name": "Action"}],
                              "studios": [{"id": 2, "name": "Example Studio"}]
                            }
                          }],
                          "paging": {"next": "https://api.myanimelist.net/v2/anime/season/2026/fall?offset=1"}
                        }
                        """, APPLICATION_JSON));

        server.expect(request -> assertSeasonRequest(request.getURI(), 1))
                .andExpect(method(GET))
                .andExpect(request -> assertClientId(request, "test-client"))
                .andRespond(withSuccess("""
                        {
                          "data": [{"node": {"id": 456, "title": "Second Example"}}],
                          "paging": {"previous": "https://api.myanimelist.net/v2/anime/season/2026/fall?offset=0"}
                        }
                        """, APPLICATION_JSON));

        List<MalAnime> anime = service.fetchCurrentSeason();

        assertEquals(List.of(123L, 456L), anime.stream().map(MalAnime::id).toList());
        assertEquals("Example", anime.get(0).title());
        assertEquals("fall", anime.get(0).startSeason().season());
        assertEquals("Example Studio", anime.get(0).studios().get(0).name());
        server.verify();
    }

    @Test
    void exposesHttpFailuresInsteadOfReturningAnEmptyList() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        RestClient client = builder.baseUrl(API_BASE_URL).build();
        MalSeasonalAnimeService service = new MalSeasonalAnimeService(
                client,
                new MalSeasonResolver(Clock.fixed(Instant.parse("2026-12-18T12:00:00Z"), ZoneOffset.UTC)));

        server.expect(request -> assertSeasonRequest(request.getURI(), 0))
                .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));

        assertThrows(HttpServerErrorException.ServiceUnavailable.class, service::fetchCurrentSeason);
        server.verify();
    }

    @Test
    void rejectsMissingClientIdAndInvalidTimeouts() {
        IllegalStateException missingClient = assertThrows(
                IllegalStateException.class,
                () -> new MalApiProperties(" ", Duration.ofSeconds(3), Duration.ofSeconds(15)));
        assertTrue(missingClient.getMessage().contains("MAL_CLIENT_ID"));

        assertThrows(
                IllegalArgumentException.class,
                () -> new MalApiProperties("configured", Duration.ZERO, Duration.ofSeconds(15)));
    }

    private static void assertSeasonRequest(URI uri, int offset) {
        assertEquals("/v2/anime/season/2026/fall", uri.getPath());
        var query = UriComponentsBuilder.fromUri(uri).build().getQueryParams();
        assertEquals("500", query.getFirst("limit"));
        assertEquals(Integer.toString(offset), query.getFirst("offset"));
        assertEquals(FIELDS, query.getFirst("fields"));
        assertEquals("api.myanimelist.net", uri.getHost());
    }

    private static void assertClientId(ClientHttpRequest request, String expected) {
        assertEquals(expected, request.getHeaders().getFirst("X-MAL-CLIENT-ID"));
    }
}
