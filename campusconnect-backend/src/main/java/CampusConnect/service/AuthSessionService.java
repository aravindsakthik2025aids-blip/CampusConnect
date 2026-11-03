package CampusConnect.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import CampusConnect.entity.AuthSession;
import CampusConnect.entity.User;
import CampusConnect.repository.AuthSessionRepository;

@Service
public class AuthSessionService {
    private static final Duration SESSION_DURATION = Duration.ofHours(12);
    private final AuthSessionRepository sessionRepository;
    private final SecureRandom secureRandom = new SecureRandom();

    public AuthSessionService(AuthSessionRepository sessionRepository) {
        this.sessionRepository = sessionRepository;
    }

    @Transactional
    public IssuedSession create(User user) {
        Instant now = Instant.now();
        sessionRepository.deleteByExpiresAtBefore(now);
        byte[] tokenBytes = new byte[32];
        secureRandom.nextBytes(tokenBytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
        Instant expiresAt = now.plus(SESSION_DURATION);
        sessionRepository.save(new AuthSession(hash(token), user.getUserId(), user.getRole(), expiresAt));
        return new IssuedSession(token, expiresAt);
    }

    @Transactional(readOnly = true)
    public AuthenticatedUser authenticate(String token) {
        return sessionRepository.findByTokenHashAndExpiresAtAfter(hash(token), Instant.now())
                .map(session -> new AuthenticatedUser(session.getUserId(), session.getRole()))
                .orElse(null);
    }

    @Transactional
    public void revoke(String token) {
        sessionRepository.deleteByTokenHash(hash(token));
    }

    private String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available", exception);
        }
    }

    public record IssuedSession(String token, Instant expiresAt) {
    }

    public record AuthenticatedUser(int userId, User.Role role) {
    }
}
