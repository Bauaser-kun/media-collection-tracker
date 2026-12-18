package com.mediacollectiontracker.provider.mal;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.web.client.RestClient;

class MalApiConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(TestBeans.class, MalApiConfiguration.class);

    @Test
    void failsApplicationConfigurationClearlyWhenClientIdIsMissing() {
        contextRunner
                .withPropertyValues(
                        "mal.client-id=",
                        "mal.connect-timeout=3s",
                        "mal.read-timeout=15s")
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure())
                            .hasStackTraceContaining("MAL_CLIENT_ID");
                });
    }

    @Test
    void buildsClientConfigurationWhenClientIdIsProvided() {
        contextRunner
                .withPropertyValues(
                        "mal.client-id=local-test-client",
                        "mal.connect-timeout=3s",
                        "mal.read-timeout=15s")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).hasBean("malRestClient");
                    assertThat(context).hasBean("applicationClock");
                });
    }

    @TestConfiguration
    @Import(MalApiConfiguration.class)
    static class TestBeans {

        @Bean
        RestClient.Builder restClientBuilder() {
            return RestClient.builder();
        }
    }
}
