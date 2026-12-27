package fr.damienjourdan.blobby_api.service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import fr.damienjourdan.blobby_api.configuration.JwtKeyConfig;

@Service 
public class TokenService {
    public static final Duration ACCESS_TTL = Duration.ofMinutes(15);

    private final JwtEncoder encoder;

    public TokenService(JwtEncoder encoder) {
        this.encoder = encoder;
    }

    public String accessToken(UUID userId, String username, List<String> roles) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer(JwtKeyConfig.ISSUER)
            .subject(username)
            .issuedAt(now)
            .expiresAt(now.plus(ACCESS_TTL))
            .claim("roles", roles)                      // e.g. ["USER", "ADMIN"]
            .claim("userId", userId)
            .build();
        return encoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }

    // ROLE_USER, ROLE_ADMIN  ->  ["USER", "ADMIN"]
    public static List<String> rolesOf(Authentication auth) {
        return auth.getAuthorities().stream()
            .map(authority -> authority.getAuthority())
            .filter(a -> a != null && a.startsWith("ROLE_"))
            .map(a -> a.substring("ROLE_".length()))
            .toList();
    }
}
