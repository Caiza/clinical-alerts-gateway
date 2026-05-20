package clinical_alerts.gateway.service;

import clinical_alerts.gateway.client.TelemetryIngestionClient;
import clinical_alerts.gateway.dto.telemetry.TelemetryDTO;
import clinical_alerts.gateway.dto.telemetry.TelemetryRaw;
import clinical_alerts.gateway.mapper.TelemetryMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class TelemetryGatewayService {

    private final TelemetryIngestionClient ingestionClient;
    private final TelemetryMapper mapper;

    @Async
    public CompletableFuture<Void> sendTelemetry(TelemetryRaw raw) {
        try {
            validate(raw);

            // Converte de Raw para DTO que o serviço de ingestão espera
            TelemetryDTO dto = mapper.rawToDTO(raw);

            log.info("Gateway → Enviando telemetria para Ingestion Service | Device: {} | Type: {}",
                    raw.getDeviceId(), raw.getType());

            // Chama o microserviço de ingestão via HTTP
            return ingestionClient.sendTelemetry(dto)
                    .thenRun(() -> log.info("Telemetria enviada com sucesso para o Ingestion Service"))
                    .exceptionally(ex -> {
                        log.error("Falha ao enviar telemetria para Ingestion Service", ex);
                        return null;
                    });

        } catch (Exception e) {
            log.error("Erro ao processar telemetria do device: {}", raw.getDeviceId(), e);
            CompletableFuture<Void> future = new CompletableFuture<>();
            future.completeExceptionally(e);
            return future;
        }
    }

    /**
     * Processa e envia várias telemetrias (Batching)
     */
    @Async
    public CompletableFuture<Void> sendBatch(List<TelemetryRaw> rawList) {
        if (rawList == null || rawList.isEmpty()) {

            return CompletableFuture.completedFuture(null);
        }

        log.info("Gateway → Enviando batch de {} telemetrias para Ingestion Service", rawList.size());

        rawList.forEach(this::sendTelemetry);

        return CompletableFuture.completedFuture(null);
    }

    private void validate(TelemetryRaw raw) {
        if (raw == null) {
            throw new IllegalArgumentException("TelemetryRaw cannot be null");
        }
        if (!StringUtils.hasText(raw.getDeviceId())) {
            throw new IllegalArgumentException("DeviceId is required");
        }
        if (!StringUtils.hasText(raw.getPatientId())) {
            throw new IllegalArgumentException("PatientId is required");
        }
        if (raw.getMeasuredValue() == null) {
            throw new IllegalArgumentException("MeasuredValue is required");
        }
        if (!StringUtils.hasText(raw.getType().name())) {
            throw new IllegalArgumentException("Type is required");
        }
    }
}