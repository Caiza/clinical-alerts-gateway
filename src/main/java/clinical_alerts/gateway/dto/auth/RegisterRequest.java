package clinical_alerts.gateway.dto.auth;

import clinical_alerts.gateway.model.Role;

public record RegisterRequest(String username, String password, String email, Role role) {

}
