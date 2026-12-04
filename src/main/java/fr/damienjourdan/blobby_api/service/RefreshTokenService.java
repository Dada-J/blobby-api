package fr.damienjourdan.blobby_api.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

@Service 
public class RefreshTokenService {
    public static final Duration REFRESH_TTL = Duration.ofDays(14);
    public static final String REFRESH_COOKIE_NAME = "refresh_token";

    record StoredToken(String username, String familyId, Instant expiresAt, boolean used) {}
    public record Rotation(String username, String newRefreshToken) {}

    private final Map<String, StoredToken> byHash = new ConcurrentHashMap<>(); // @todo a DB table in real life
    private final SecureRandom random = new SecureRandom();

    public String issue(String username) {
        return issue(username, UUID.randomUUID().toString());
    }

    public synchronized Rotation rotate(String rawToken) {
        if (rawToken.isEmpty()) {
            throw new BadCredentialsException("Undefinied refresh token");
        }

        String hash = sha256(rawToken);
        StoredToken stored = byHash.get(hash);
        
        if (stored == null) {
            throw new BadCredentialsException("Unknown refresh token");
        }

        if (stored.used()) {
            revokeFamily(stored.familyId());
            throw new BadCredentialsException("Refresh token reuse detected; please log in again");
        }

        if (stored.expiresAt().isBefore(Instant.now())) {
            throw new BadCredentialsException("Refresh token expired");
        }

        byHash.put(hash, new StoredToken(stored.username(), stored.familyId(), stored.expiresAt(), true));
        
        return new Rotation(stored.username(), issue(stored.username(), stored.familyId()));
    }

    private String issue(String username, String familyId) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        byHash.put(sha256(raw), new StoredToken(username, familyId, Instant.now().plus(REFRESH_TTL), false));
        return raw;
    }

    private void revokeFamily(String familyId) {
        byHash.values().removeIf(t -> t.familyId().equals(familyId));
    }

    private String sha256(String raw) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algorithme SHA-256 indisponible", e);
        }
    }

    public void revoke(String token) {
        this.byHash.remove(sha256(token));
    }
}
