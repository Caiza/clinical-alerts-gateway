package clinical_alerts.gateway.mapper;


import clinical_alerts.gateway.dto.telemetry.TelemetryDTO;
import clinical_alerts.gateway.dto.telemetry.TelemetryRaw;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class TelemetryMapper {

      public static TelemetryDTO rawToDTO(TelemetryRaw raw) {
        if (raw == null){
            return null;
        }
          return TelemetryDTO.builder()
                  .deviceId(raw.getDeviceId())
                  .patientId(raw.getPatientId())
                  .type(raw.getType())
                  .measuredValue(raw.getMeasuredValue())
                  .unit(raw.getUnit())
                  .timestamp(raw.getTimestamp())
                  .optionalMetadata(raw.getOptionalMetadata())
                  .eventId(UUID.randomUUID().toString())

                  .build();
      }
}


