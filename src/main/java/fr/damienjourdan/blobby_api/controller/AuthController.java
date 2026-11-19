package fr.damienjourdan.blobby_api.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import fr.damienjourdan.blobby_api.security.SecurityUser;
import fr.damienjourdan.blobby_api.service.RefreshTokenService;
import fr.damienjourdan.blobby_api.service.TokenService;

@RestController 
@RequestMapping ("/auth")
public class AuthController {
    record LoginRequest(String username, String password) {}
    record TokenResponse(String accessToken, String refreshToken, String tokenType, long expiresIn) {}

    private final AuthenticationManager authManager;
    private final TokenService tokens;
    private final RefreshTokenService refreshTokens;

    public AuthController(
        AuthenticationManager authManager,
        TokenService tokens,
        RefreshTokenService refreshTokens
    ) {
        this.authManager = authManager;
        this.tokens = tokens;
        this.refreshTokens = refreshTokens;
    }

    @PostMapping("/login")
    public TokenResponse login(@RequestBody LoginRequest req) {
        Authentication auth = authManager.authenticate(
            UsernamePasswordAuthenticationToken.unauthenticated(req.username(), req.password()));
        SecurityUser securityUser = (SecurityUser) auth.getPrincipal();
        String access = tokens.accessToken(securityUser.getId(), auth.getName(), TokenService.rolesOf(auth));
        return new TokenResponse(access, refreshTokens.issue(auth.getName()), "Bearer",
                TokenService.ACCESS_TTL.toSeconds());
    }

    @ExceptionHandler(AuthenticationException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ProblemDetail onAuthFailure(AuthenticationException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }
}
