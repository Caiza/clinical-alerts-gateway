package clinical_alerts.gateway.controller;

import clinical_alerts.gateway.dto.telemetry.TelemetryRaw;
import clinical_alerts.gateway.service.TelemetryGatewayService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/telemetry")
@RequiredArgsConstructor
public class TelemetryController {

    private final TelemetryGatewayService telemetryGatewayService;

    @PostMapping("/batch")
    public ResponseEntity<String> receiveBatch(@RequestBody @Valid List<TelemetryRaw> rawList) {
        log.info("Received batch telemetry with {} items", rawList.size());
        telemetryGatewayService.sendBatch(rawList);
        return ResponseEntity.accepted().body("Batch of " + rawList.size() +" telemetry received and is being processed.");
    }

    @PostMapping("/raw")
    public ResponseEntity<String> receiveRaw(@RequestBody TelemetryRaw raw){
        log.info("Received telemetry for device: {}, type: {}, value: {}{} at {}",
                raw.getDeviceId(), raw.getType(), raw.getMeasuredValue(), raw.getUnit(), raw.getTimestamp());
        telemetryGatewayService.sendTelemetry(raw);
        return ResponseEntity.accepted().body("Telemetry forwarded to ingestion service");
    }

}
