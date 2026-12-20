package fr.damienjourdan.blobby_api.configuration;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class JwtKeyConfig {
    private final CustomProperties props;

    public static final String ISSUER = "https://api.example.com";

    @Bean
    public KeyPair jwtSigningKey() throws Exception {
        byte[] privateKeyBytes = loadKeyBytes(props.jwt().privateKeyLocation());
        byte[] publicKeyBytes = loadKeyBytes(props.jwt().publicKeyLocation());

        PrivateKey privateKey = getPrivateKey(privateKeyBytes);
        PublicKey publicKey = getPublicKey(publicKeyBytes);

        return new KeyPair(publicKey, privateKey);
    }

    private byte[] loadKeyBytes(Resource resource) throws Exception {
        try (InputStream inputStream = resource.getInputStream()) {
            String keyContent = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);

            String cleanedKey = keyContent
                    .replace("-----BEGIN PRIVATE KEY-----", "")
                    .replace("-----END PRIVATE KEY-----", "")
                    .replace("-----BEGIN PUBLIC KEY-----", "")
                    .replace("-----END PUBLIC KEY-----", "")
                    .replaceAll("\\s", "");

            return Base64.getDecoder().decode(cleanedKey);
        }
    }

    private PrivateKey getPrivateKey(byte[] keyBytes) throws Exception {
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        return kf.generatePrivate(spec);
    }

    private PublicKey getPublicKey(byte[] keyBytes) throws Exception {
        X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        return kf.generatePublic(spec);
    }

    @Bean
    JwtEncoder jwtEncoder(KeyPair key) {
        return NimbusJwtEncoder
                .withKeyPair((RSAPublicKey) key.getPublic(), (RSAPrivateKey) key.getPrivate())
                .build();
    }

    @Bean
    JwtDecoder jwtDecoder(KeyPair key) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withPublicKey((RSAPublicKey) key.getPublic()).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(ISSUER));
        return decoder;
    }
}