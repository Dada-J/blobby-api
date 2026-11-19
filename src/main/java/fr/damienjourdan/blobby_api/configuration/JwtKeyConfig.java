package fr.damienjourdan.blobby_api.configuration;

import java.nio.file.Files;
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
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

@Configuration 
public class JwtKeyConfig {
    public static final String ISSUER = "https://api.example.com";

    @Bean
    public KeyPair jwtSigningKey() throws Exception {
        // Option A : Charger depuis le classpath (ex: src/main/resources/keys/)
        byte[] privateKeyBytes = loadKeyBytes("keys/private.pem");
        byte[] publicKeyBytes = loadKeyBytes("keys/public.pem");

        // Conversion de la clé privée (Format PKCS#8)
        PrivateKey privateKey = getPrivateKey(privateKeyBytes);

        // Conversion de la clé publique (Format X.509)
        PublicKey publicKey = getPublicKey(publicKeyBytes);

        return new KeyPair(publicKey, privateKey);
    }

    private byte[] loadKeyBytes(String path) throws Exception {
        ClassPathResource resource = new ClassPathResource(path);
        String keyContent = new String(Files.readAllBytes(resource.getFile().toPath()));

        // Nettoyage des en-têtes PEM, retours à la ligne et espaces
        String cleanedKey = keyContent
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s", "");

        return Base64.getDecoder().decode(cleanedKey);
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
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(ISSUER)); // exp, nbf and iss
        return decoder;
    }
}
