package clinical_alerts.gateway.service;

import clinical_alerts.gateway.Repository.UserRepository;
import clinical_alerts.gateway.config.PasswordEncoderConfig;
import clinical_alerts.gateway.dto.auth.LoginRequest;
import clinical_alerts.gateway.dto.auth.RegisterRequest;
import clinical_alerts.gateway.entity.UserEntity;
import clinical_alerts.gateway.model.Role;
import clinical_alerts.gateway.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Slf4j

@Transactional
@Service
@RequiredArgsConstructor
public class UserService {

    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserRepository userRepository;


    public void register(RegisterRequest registerRequest) {
        try {
            if (registerRequest.username() == null || registerRequest.password() == null) {
                throw new IllegalArgumentException("Username and password must be provided");
            }
            if (userRepository.existsByEmail(registerRequest.email())) {
                throw new IllegalArgumentException("Email already in use");
            }
            if (userRepository.existsByUsername(registerRequest.username())) {
                throw new IllegalArgumentException("Username already in use");
            }

            UserEntity user = new UserEntity();
            user.setUsername(registerRequest.username());
            user.setPassword(passwordEncoder.encode(registerRequest.password()));
            user.setEmail(registerRequest.email());
            user.setRole(registerRequest.role() != null ? registerRequest.role() : Role.ROLE_DEVICE);
            user.setEnabled(true);
            user.setCreatedAt(Instant.now());
            user.setUpdatedAt(Instant.now());

            userRepository.save(user);
            log.info("Registered new user: {} | Role : {} ", user.getUsername(), user.getRole());
        } catch (Exception e) {
            log.error("❌ Erro ao registrar usuário: {}", e.getMessage(), e);
            throw e;   // Re-lança para o controller tratar
        }
    }

    public String login(LoginRequest loginRequest) {

        try {


            UserEntity user = userRepository.findByUsername(loginRequest.username())
                    .orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));

            log.info("✅ Usuário encontrado: {} | Role: {}", user.getUsername(), user.getRole());
            boolean senhaCorreta = passwordEncoder.matches(loginRequest.password(), user.getPassword());
            log.info("🔑 Senha correta? {}", senhaCorreta);

            if (!passwordEncoder.matches(loginRequest.password(), user.getPassword())) {
                throw new IllegalArgumentException("Invalid username or password");
            }

            if (!user.isEnabled()) {
                throw new IllegalArgumentException("User account is disabled");
            }

            String token = jwtService.generateToken(user.getUsername(), user.getRole());
            log.info("User logged in: {} | Role : {} ", user.getUsername(), user.getRole());
            return token;

        } catch (Exception e) {
            log.error("❌ Erro ao fazer login para {}  {} : {}", loginRequest.username(), e.getMessage());
            throw e;
        }
    }
}
