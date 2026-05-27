package clinical_alerts.gateway.security.service;

import clinical_alerts.gateway.security.model.UserContext;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class InternalAuthService {

    @Value("${internal.jwt.secret}")
    private String secret;

    @Value("${internal.jwt.expiration:300000}")
    private long expiration;

    public String generateInternalToken(UserContext user) {
        return Jwts.builder()
                .subject(user.getUserId().toString())
                .claim("roles", user.getRoles())
                .claim("tenantId", user.getTenantId())
                .claim("source", "api-gateway")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(Keys.hmacShaKeyFor(secret.getBytes()))
                .compact();
    }
}
