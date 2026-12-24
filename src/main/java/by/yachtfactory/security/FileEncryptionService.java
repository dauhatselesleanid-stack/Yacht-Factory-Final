package by.yachtfactory.security;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

public class FileEncryptionService {
    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int IV_LENGTH = 12;
    private static final int TAG_LENGTH = 128;
    private final SecretKey secretKey;

    public FileEncryptionService(SecretKey secretKey) {
        this.secretKey = secretKey;
    }

    public void encryptFile(Path input, Path output) {
        try {
            byte[] data = Files.readAllBytes(input);
            byte[] iv = new byte[IV_LENGTH];
            new SecureRandom().nextBytes(iv);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, new GCMParameterSpec(TAG_LENGTH, iv));
            byte[] encrypted = cipher.doFinal(data);

            byte[] result = ByteBuffer.allocate(iv.length + encrypted.length)
                    .put(iv)
                    .put(encrypted)
                    .array();

            Files.createDirectories(output.toAbsolutePath().getParent());
            Files.write(output, result);
        } catch (IOException | GeneralSecurityException exception) {
            throw new IllegalStateException("Ошибка шифрования файла", exception);
        }
    }

    public void decryptFile(Path input, Path output) {
        try {
            byte[] encryptedFile = Files.readAllBytes(input);
            byte[] iv = Arrays.copyOfRange(encryptedFile, 0, IV_LENGTH);
            byte[] encrypted = Arrays.copyOfRange(encryptedFile, IV_LENGTH, encryptedFile.length);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, new GCMParameterSpec(TAG_LENGTH, iv));
            byte[] data = cipher.doFinal(encrypted);

            Files.createDirectories(output.toAbsolutePath().getParent());
            Files.write(output, data);
        } catch (IOException | GeneralSecurityException exception) {
            throw new IllegalStateException("Ошибка расшифровки файла", exception);
        }
    }
}
