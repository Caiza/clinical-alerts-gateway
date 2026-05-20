package clinical_alerts.gateway.config;

import clinical_alerts.gateway.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/**",
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/api/telemetry/test").permitAll()   // endpoints públicos

                        .requestMatchers("/api/telemetry/raw",
                                "/api/telemetry/batch").hasAnyRole("DEVICE", "ADMIN") // endpoints restritos a DEVICE e ADMIN
                        .requestMatchers("/api/auth/**").permitAll() // endpoints de autenticação públicos
                        .requestMatchers("/api/users/**").hasRole("ADMIN") // endpoints de gerenciamento de usuários restritos a ADMIN
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

}
