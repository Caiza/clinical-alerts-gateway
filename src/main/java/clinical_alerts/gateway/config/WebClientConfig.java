package clinical_alerts.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;

@Configuration
public class WebClientConfig {

    @Value("${telemetry.ingestion.base-url:http://clinical-alerts-ingestion:8081}")
    private String ingestionBaseUrl;

    @Bean
    public WebClient ingestionWebClient(WebClient.Builder builder) {

        return builder
                .baseUrl(ingestionBaseUrl)

                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)

                // Timeout global
                .filter((request, next) -> next.exchange(request)
                        .timeout(Duration.ofSeconds(10)))

                .build();
    }

}