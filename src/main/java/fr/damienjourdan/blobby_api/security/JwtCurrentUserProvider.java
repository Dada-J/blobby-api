package fr.damienjourdan.blobby_api.security;

import java.util.UUID;

import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import fr.damienjourdan.blobby_api.model.Player;
import fr.damienjourdan.blobby_api.repository.PlayerRepository;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class JwtCurrentUserProvider implements CurrentUserProvider {
    private static final String USER_ID_CLAIM = "userId";
    
    private final PlayerRepository playerRepository;

    @Override
    public UUID currentUserId() {
        Jwt jwt = extractJwt();
        String rawId = jwt.getClaimAsString(USER_ID_CLAIM);

        if (rawId == null) {
            throw new AuthenticationCredentialsNotFoundException("Claim JWT manquant : " + USER_ID_CLAIM);
        }

        if (rawId == null || rawId.isBlank()) {
            throw new BadCredentialsException("Claim userId manquant");
        }

        try {
            return UUID.fromString(rawId);
        } catch (NumberFormatException exception) {
            throw new BadCredentialsException("Claim userId invalide", exception);
        }
    }

    @Override
    public Player currentUser() {
        return playerRepository.findById(this.currentUserId()).orElseThrow();
    }

    private Jwt extractJwt() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AuthenticationCredentialsNotFoundException("Utilisateur non authentifié");
        }
        
        if (!(authentication instanceof JwtAuthenticationToken jwtAuthenticationToken)) {
            throw new AuthenticationCredentialsNotFoundException("Authentification JWT attendue");
        }

        return jwtAuthenticationToken.getToken();
    }
}
