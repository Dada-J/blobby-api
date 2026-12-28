package fr.damienjourdan.blobby_api.service.ws;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class JwtStompChannelInterceptor implements ChannelInterceptor {

    private final JwtDecoder jwtDecoder;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor =
            MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor == null || !StompCommand.CONNECT.equals(accessor.getCommand())) {
            return message;
        }

        String authHeader = accessor.getFirstNativeHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new BadCredentialsException("En-tête Bearer JWT manquant sur STOMP CONNECT");
        }

        String token = authHeader.substring(7).trim();
        Jwt jwt;
        try {
            jwt = jwtDecoder.decode(token);
        } catch (JwtException ex) {
            throw new BadCredentialsException("JWT invalide ou expiré", ex);
        }

        UUID userId = extractUserId(jwt);

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setPrincipalClaimName("sub");
        converter.setJwtGrantedAuthoritiesConverter(
            j -> List.of(new SimpleGrantedAuthority("ROLE_PLAYER"))
        );

        JwtAuthenticationToken authentication =
            (JwtAuthenticationToken) converter.convert(jwt);

        // Garantit que Principal.getName() vaut exactement l'UUID canonique
        JwtAuthenticationToken uuidPrincipalAuth = new JwtAuthenticationToken(
            jwt,
            authentication != null ? authentication.getAuthorities() : List.of(),
            userId.toString()
        );

        accessor.setUser(uuidPrincipalAuth);
        return message;
    }

    private UUID extractUserId(Jwt jwt) {
        String subject = jwt.getSubject();
        if (subject == null || subject.isBlank()) {
            throw new BadCredentialsException("Claim sub manquant dans le JWT");
        }
        try {
            return UUID.fromString(subject.trim());
        } catch (IllegalArgumentException ex) {
            throw new BadCredentialsException("Claim sub n'est pas un UUID valide", ex);
        }
    }
}