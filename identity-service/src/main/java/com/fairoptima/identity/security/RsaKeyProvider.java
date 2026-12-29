package com.fairoptima.identity.security;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.RSAKey;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.interfaces.RSAPrivateCrtKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.RSAPublicKeySpec;
import java.util.Base64;

/**
 * RSA anahtarını dosyadan yükler, dosya yoksa ilk açılışta üretir.
 * Dosya saklandığı için servis yeniden başlayınca eski token'lar geçerli kalır.
 */
@Component
public class RsaKeyProvider {

    private static final Logger log = LoggerFactory.getLogger(RsaKeyProvider.class);
    private static final String HEADER = "-----BEGIN PRIVATE KEY-----";
    private static final String FOOTER = "-----END PRIVATE KEY-----";

    private final RSAKey rsaKey;

    public RsaKeyProvider(@Value("${app.jwt.private-key-path}") Path path)
            throws IOException, GeneralSecurityException, JOSEException {
        if (Files.notExists(path)) {
            generate(path);
        }
        RSAPrivateCrtKey privateKey = read(path);
        RSAPublicKey publicKey = (RSAPublicKey) KeyFactory.getInstance("RSA").generatePublic(
                new RSAPublicKeySpec(privateKey.getModulus(), privateKey.getPublicExponent()));
        this.rsaKey = new RSAKey.Builder(publicKey)
                .privateKey(privateKey)
                .keyUse(KeyUse.SIGNATURE)
                .algorithm(JWSAlgorithm.RS256)
                .keyIDFromThumbprint()
                .build();
    }

    /** İmzalama için. Özel anahtarı içerir, asla yanıta yazılmaz. */
    RSAKey signingKey() {
        return rsaKey;
    }

    /** JWKS için yalnızca açık kısım. */
    public RSAKey publicKey() {
        return rsaKey.toPublicJWK();
    }

    private static void generate(Path path) throws IOException, GeneralSecurityException {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        PrivateKey key = generator.generateKeyPair().getPrivate();
        String pem = HEADER + "\n"
                + Base64.getMimeEncoder(64, "\n".getBytes()).encodeToString(key.getEncoded())
                + "\n" + FOOTER + "\n";
        if (path.toAbsolutePath().getParent() != null) {
            Files.createDirectories(path.toAbsolutePath().getParent());
        }
        // Önce izinleri daralt, sonra yaz: anahtar bir an bile herkese açık kalmaz
        Files.createFile(path);
        if (Files.getFileStore(path).supportsFileAttributeView("posix")) {
            Files.setPosixFilePermissions(path, PosixFilePermissions.fromString("rw-------"));
        }
        Files.writeString(path, pem, StandardOpenOption.WRITE);
        log.info("Yeni RSA anahtari uretildi: {}", path.toAbsolutePath());
    }

    private static RSAPrivateCrtKey read(Path path) throws IOException, GeneralSecurityException {
        String base64 = Files.readString(path).replace(HEADER, "").replace(FOOTER, "").replaceAll("\\s", "");
        return (RSAPrivateCrtKey) KeyFactory.getInstance("RSA")
                .generatePrivate(new PKCS8EncodedKeySpec(Base64.getDecoder().decode(base64)));
    }
}
