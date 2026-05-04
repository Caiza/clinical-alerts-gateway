package clinical_alerts.gateway.mapper;


import clinical_alerts.gateway.dto.TelemetryDTO;
import clinical_alerts.gateway.dto.TelemetryRaw;
import org.springframework.stereotype.Component;

@Component
public class TelemetryMapper {

      public static TelemetryDTO rawToDTO(TelemetryRaw telemetryRaw) {
        if (telemetryRaw == null){
            return null;
        }
        return TelemetryDTO.builder()
                .deviceId(String.valueOf(telemetryRaw.getDeviceId()))
                .patientId(String.valueOf(telemetryRaw.getPatientId()))
                .type(telemetryRaw.getType())
                .timestamp(telemetryRaw.getTimestamp())
                .optionalMetadata(telemetryRaw.getOptionalMetadata())
                .measuredValue(telemetryRaw.getMeasuredValue())
                .unit(telemetryRaw.getUnit())
                .eventId(telemetryRaw.getEventId())
                .build();
    }
}
