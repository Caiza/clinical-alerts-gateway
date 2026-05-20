package clinical_alerts.gateway.client;

import clinical_alerts.gateway.dto.telemetry.TelemetryDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
@RequiredArgsConstructor
public class TelemetryIngestionClient {

    private final WebClient telemetryWebClient;

    public CompletableFuture<Void> sendTelemetry(TelemetryDTO dto) {
        return telemetryWebClient.post()
                .uri("/api/telemetry")
                .bodyValue(dto)
                .retrieve()
                .toBodilessEntity()
                .timeout(java.time.Duration.ofSeconds(10))
                .doOnSuccess(resp -> log.info("Telemetry sent successfully : {}", dto.getDeviceId()))
                .doOnError(ex -> log.error("Failed to send telemetry for device: {}", dto.getDeviceId(), ex))
                .then()
                .toFuture();
    }

}
