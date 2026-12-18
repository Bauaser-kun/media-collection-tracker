package com.mediacollectiontracker.provider.mal;

import java.net.http.HttpClient;
import java.time.Clock;
import java.time.ZoneId;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties(MalApiProperties.class)
public class MalApiConfiguration {

    static final String API_BASE_URL = "https://api.myanimelist.net/v2";
    static final ZoneId POLAND_ZONE = ZoneId.of("Europe/Warsaw");

    @Bean
    RestClient malRestClient(RestClient.Builder builder, MalApiProperties properties) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(properties.connectTimeout())
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(properties.readTimeout());

        return builder
                .baseUrl(API_BASE_URL)
                .requestFactory(requestFactory)
                .defaultHeader("X-MAL-CLIENT-ID", properties.clientId())
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    @Bean
    Clock applicationClock() {
        return Clock.system(POLAND_ZONE);
    }
}
