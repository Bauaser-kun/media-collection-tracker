package com.mediacollectiontracker.provider.mal;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.client.MockClientHttpResponse;
import org.springframework.web.client.RestClient;

class MalApiConfigurationTest {

    private static final AtomicReference<String> capturedClientId = new AtomicReference<>();

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(TestBeans.class, MalApiConfiguration.class);

    @Test
    void loadsClientIdFromOptionalEnvFileAndUsesItInMalRequestHeader(@TempDir Path temporaryDirectory)
            throws IOException {
        contextRunnerWithTestEnvironmentFile(temporaryDirectory, null)
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context.getBean(MalApiProperties.class).clientId()).isEqualTo("file-test-client-id");

                    context.getBean("malRestClient", RestClient.class)
                            .get()
                            .uri("/test")
                            .retrieve()
                            .toBodilessEntity();

                    assertThat(capturedClientId.get()).isEqualTo("file-test-client-id");
                });
    }

    @Test
    void environmentStylePropertyOverridesClientIdFromEnvFile(@TempDir Path temporaryDirectory)
            throws IOException {
        contextRunnerWithTestEnvironmentFile(temporaryDirectory, "runtime-test-client-id")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context.getBean(MalApiProperties.class).clientId()).isEqualTo("runtime-test-client-id");

                    context.getBean("malRestClient", RestClient.class)
                            .get()
                            .uri("/test")
                            .retrieve()
                            .toBodilessEntity();

                    assertThat(capturedClientId.get()).isEqualTo("runtime-test-client-id");
                });
    }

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

    private ApplicationContextRunner contextRunnerWithTestEnvironmentFile(
            Path temporaryDirectory,
            String runtimeClientId) throws IOException {
        Path envFile = temporaryDirectory.resolve(".env");
        Files.writeString(envFile, "MAL_CLIENT_ID=file-test-client-id\n", StandardCharsets.UTF_8);

        String productionConfig;
        try (InputStream configStream = getClass().getResourceAsStream("/application.properties")) {
            if (configStream == null) {
                throw new IOException("Could not load application.properties test fixture.");
            }
            productionConfig = new String(configStream.readAllBytes(), StandardCharsets.UTF_8);
        }

        String testConfig = productionConfig.replace(
                "optional:file:.env[.properties]",
                "optional:" + envFile.toUri() + "[.properties]");
        assertThat(testConfig).contains("spring.config.import=optional:" + envFile.toUri() + "[.properties]");
        Path configFile = temporaryDirectory.resolve("application.properties");
        Files.writeString(configFile, testConfig, StandardCharsets.UTF_8);
        capturedClientId.set(null);

        ApplicationContextRunner configuredRunner = contextRunner
                .withInitializer(new ConfigDataApplicationContextInitializer())
                .withPropertyValues("spring.config.location=" + configFile.toUri());
        if (runtimeClientId != null) {
            configuredRunner = configuredRunner.withPropertyValues("MAL_CLIENT_ID=" + runtimeClientId);
        }
        return configuredRunner;
    }

    @TestConfiguration
    @Import(MalApiConfiguration.class)
    static class TestBeans {

        @Bean
        RestClient.Builder restClientBuilder() {
            return RestClient.builder().requestInterceptor((request, body, execution) -> {
                capturedClientId.set(request.getHeaders().getFirst("X-MAL-CLIENT-ID"));
                return new MockClientHttpResponse(new byte[0], HttpStatus.OK);
            });
        }
    }
}
