package fr.damienjourdan.blobby_api.controller;

import java.time.Duration;
import java.util.ArrayList;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import fr.damienjourdan.blobby_api.security.SecurityUser;
import fr.damienjourdan.blobby_api.service.RefreshTokenService;
import fr.damienjourdan.blobby_api.service.TokenService;
import fr.damienjourdan.blobby_api.service.UserDetailsServiceImpl;

@RestController 
@RequestMapping ("/auth")
public class AuthController {
    record LoginRequest(String username, String password) {}
    record TokenResponse(String accessToken, String tokenType, long expiresIn) {}

    private final AuthenticationManager authManager;
    private final TokenService tokens;
    private final RefreshTokenService refreshTokens;
    private final UserDetailsServiceImpl userDetailsServiceImpl;

    public AuthController(
        AuthenticationManager authManager,
        TokenService tokens,
        RefreshTokenService refreshTokens,
        UserDetailsServiceImpl userDetailsServiceImpl
    ) {
        this.authManager = authManager;
        this.tokens = tokens;
        this.refreshTokens = refreshTokens;
        this.userDetailsServiceImpl = userDetailsServiceImpl;
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody LoginRequest req) {
        Authentication auth = authManager.authenticate(
            UsernamePasswordAuthenticationToken.unauthenticated(req.username(), req.password())
        );
        SecurityUser securityUser = (SecurityUser) auth.getPrincipal();
        String access = tokens.accessToken(securityUser.getId(), auth.getName(), TokenService.rolesOf(auth));

        ResponseCookie refreshCookie = ResponseCookie.from(RefreshTokenService.REFRESH_COOKIE_NAME, refreshTokens.issue(auth.getName()))
            .httpOnly(true)
            .secure(true) // true en HTTPS / production (en dev HTTP local sur localhost, vérifiez selon votre navigateur)
            .sameSite("Lax") // ou "Strict" ; "None" uniquement si cross-origin en HTTPS
            .path("/auth")
            .maxAge(RefreshTokenService.REFRESH_TTL)
            .build()
        ;
        
        TokenResponse body = new TokenResponse(
            access,
            "Bearer", 
            TokenService.ACCESS_TTL.toSeconds()
        );

        return ResponseEntity.ok()
            .header(HttpHeaders.SET_COOKIE, refreshCookie.toString())
            .body(body);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@CookieValue(name = RefreshTokenService.REFRESH_COOKIE_NAME, required = false) String refreshToken) {
        if (refreshToken != null && !refreshToken.isBlank()) {
            refreshTokens.revoke(refreshToken);
        }

        ResponseCookie clearedCookie = ResponseCookie.from("refresh_token", "")
            .httpOnly(true)
            .secure(true) // true en prod HTTPS ; alignez avec votre config login
            .sameSite("Lax")
            .path("/auth")
            .maxAge(Duration.ZERO)
            .build()
        ;

        return ResponseEntity.noContent()
            .header(HttpHeaders.SET_COOKIE, clearedCookie.toString())
            .build();
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(
            @CookieValue(name = RefreshTokenService.REFRESH_COOKIE_NAME, required = false, defaultValue = "") String refreshToken
    ) {
        RefreshTokenService.Rotation rotated = refreshTokens.rotate(refreshToken);

        SecurityUser securityUser = (SecurityUser) userDetailsServiceImpl.loadUserByUsername(rotated.username());
        
        UsernamePasswordAuthenticationToken auth =
            UsernamePasswordAuthenticationToken.authenticated(
                    securityUser,
                    null,
                    securityUser.getAuthorities()
            );

        String newAccessToken = tokens.accessToken(
                securityUser.getId(),
                auth.getName(),
                TokenService.rolesOf(auth)
        );

        ResponseCookie newRefreshCookie = ResponseCookie.from(RefreshTokenService.REFRESH_COOKIE_NAME, rotated.newRefreshToken())
                .httpOnly(true)
                .secure(true) // false en dev http://localhost, true en prod HTTPS
                .sameSite("Lax")
                .path("/auth")
                .maxAge(RefreshTokenService.REFRESH_TTL)
                .build();

        TokenResponse body = new TokenResponse(
                newAccessToken,
                "Bearer",
                TokenService.ACCESS_TTL.toSeconds()
        );

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, newRefreshCookie.toString())
                .body(body);
    }

    @ExceptionHandler(AuthenticationException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ProblemDetail onAuthFailure(AuthenticationException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }
}
