package by.yachtfactory.security;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

public final class PasswordManager {
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 600000;
    private static final int SALT_LENGTH = 16;
    private static final int KEY_LENGTH = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordManager() {
    }

    public static SecretKey create(char[] password, Path passwordFile) throws IOException {
        byte[] passwordSalt = new byte[SALT_LENGTH];
        byte[] encryptionSalt = new byte[SALT_LENGTH];
        RANDOM.nextBytes(passwordSalt);
        RANDOM.nextBytes(encryptionSalt);

        byte[] passwordHash = derive(password, passwordSalt, ITERATIONS);
        String data = ITERATIONS + "$"
                + Base64.getEncoder().encodeToString(passwordSalt) + "$"
                + Base64.getEncoder().encodeToString(passwordHash) + "$"
                + Base64.getEncoder().encodeToString(encryptionSalt);

        Files.createDirectories(passwordFile.toAbsolutePath().getParent());
        Files.writeString(passwordFile, data, StandardCharsets.UTF_8);

        return createKey(password, encryptionSalt, ITERATIONS);
    }

    public static SecretKey authenticate(char[] password, Path passwordFile) throws IOException {
        String[] parts = Files.readString(passwordFile, StandardCharsets.UTF_8).split("\\$");
        int iterations = Integer.parseInt(parts[0]);
        byte[] passwordSalt = Base64.getDecoder().decode(parts[1]);
        byte[] expectedHash = Base64.getDecoder().decode(parts[2]);
        byte[] encryptionSalt = Base64.getDecoder().decode(parts[3]);
        byte[] actualHash = derive(password, passwordSalt, iterations);

        if (!MessageDigest.isEqual(expectedHash, actualHash)) {
            throw new IllegalArgumentException("Неверный пароль");
        }

        return createKey(password, encryptionSalt, iterations);
    }

    private static SecretKey createKey(char[] password, byte[] salt, int iterations) {
        return new SecretKeySpec(derive(password, salt, iterations), "AES");
    }

    private static byte[] derive(char[] password, byte[] salt, int iterations) {
        PBEKeySpec specification = new PBEKeySpec(password, salt, iterations, KEY_LENGTH);
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
            return factory.generateSecret(specification).getEncoded();
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Ошибка обработки пароля", exception);
        } finally {
            specification.clearPassword();
        }
    }
}
