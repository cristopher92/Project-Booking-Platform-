package com.deidda.booking_platform.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.nio.file.Files;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Configuration
public class RsaKeyConfig {

    private final JwtProperties jwtProperties;

    public RsaKeyConfig(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
    }

    /** Loads and creates the RSA private key used for signing tokens. */
    @Bean
    public RSAPrivateKey rsaPrivateKey() {
        try {
            byte[] privateKeyBytes = loadPrivateKey();
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(privateKeyBytes);

            KeyFactory keyFactory = KeyFactory.getInstance("RSA");

            return (RSAPrivateKey) keyFactory.generatePrivate(keySpec);

        } catch (IOException | GeneralSecurityException e) {
            throw new IllegalStateException("Unable to load RSA private key", e);
        }
    }

    /** Loads and creates the RSA public key used for validating tokens. */
    @Bean
    public RSAPublicKey rsaPublicKey() {
        try {
            byte[] publicKeyBytes = loadPublicKey();
            X509EncodedKeySpec keySpec = new X509EncodedKeySpec(publicKeyBytes);

            KeyFactory keyFactory = KeyFactory.getInstance("RSA");

            return (RSAPublicKey) keyFactory.generatePublic(keySpec);

        } catch (IOException | GeneralSecurityException e) {
            throw new IllegalStateException("Unable to load RSA public key", e);
        }
    }

    /** Reads and decodes the configured private key. */
    private byte[] loadPrivateKey() throws IOException {
        String privateKey = Files.readString(jwtProperties.privateKeyPath());

        return Base64.getDecoder().decode(normalizeKey(privateKey, "PRIVATE"));
    }

    /** Reads and decodes the configured public key. */
    private byte[] loadPublicKey() throws IOException {
        String publicKey = Files.readString(jwtProperties.publicKeyPath());

        return Base64.getDecoder().decode(normalizeKey(publicKey, "PUBLIC"));
    }

    /** Removes the PEM envelope and whitespace from a key. */
    private String normalizeKey(String key, String type) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("PEM key cannot be null or blank");
        }

        String header = "-----BEGIN " + type + " KEY-----";
        String footer = "-----END " + type + " KEY-----";

        String normalizedKey = key.trim();

        if (!normalizedKey.startsWith(header) || !normalizedKey.endsWith(footer)) {
            throw new IllegalArgumentException("Malformed PEM key: expected " + type + " KEY");
        }

        normalizedKey = normalizedKey.substring(
                header.length(),
                normalizedKey.length() - footer.length()
        );

        return normalizedKey.replaceAll("\\s", "");
    }
}
