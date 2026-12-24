package by.yachtfactory.security;

import java.nio.file.Files;
import java.nio.file.Path;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FileEncryptionServiceTest {
    @TempDir
    Path tempDirectory;

    @Test
    void encryptsAndDecryptsFile() throws Exception {
        Path input = tempDirectory.resolve("input.txt");
        Path encrypted = tempDirectory.resolve("input.enc");
        Path output = tempDirectory.resolve("output.txt");
        byte[] source = "Данные яхтенной фабрики".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        Files.write(input, source);
        FileEncryptionService service = new FileEncryptionService(new SecretKeySpec(new byte[32], "AES"));

        service.encryptFile(input, encrypted);
        service.decryptFile(encrypted, output);

        assertArrayEquals(source, Files.readAllBytes(output));
        assertNotEquals(new String(source, java.nio.charset.StandardCharsets.UTF_8),
                Files.readString(encrypted, java.nio.charset.StandardCharsets.ISO_8859_1));
    }

    @Test
    void rejectsAnotherKey() throws Exception {
        Path input = tempDirectory.resolve("input.txt");
        Path encrypted = tempDirectory.resolve("input.enc");
        Path output = tempDirectory.resolve("output.txt");
        Files.writeString(input, "Yacht data");

        new FileEncryptionService(new SecretKeySpec(new byte[32], "AES"))
                .encryptFile(input, encrypted);

        byte[] anotherKey = new byte[32];
        anotherKey[0] = 1;
        FileEncryptionService anotherService = new FileEncryptionService(
                new SecretKeySpec(anotherKey, "AES")
        );
        assertThrows(IllegalStateException.class,
                () -> anotherService.decryptFile(encrypted, output));
    }

    @Test
    void rejectsChangedEncryptedFile() throws Exception {
        Path input = tempDirectory.resolve("input.txt");
        Path encrypted = tempDirectory.resolve("input.enc");
        Path output = tempDirectory.resolve("output.txt");
        Files.writeString(input, "Yacht data");
        FileEncryptionService service = new FileEncryptionService(new SecretKeySpec(new byte[32], "AES"));
        service.encryptFile(input, encrypted);
        byte[] bytes = Files.readAllBytes(encrypted);
        bytes[bytes.length - 1] ^= 1;
        Files.write(encrypted, bytes);

        assertThrows(IllegalStateException.class, () -> service.decryptFile(encrypted, output));
    }
}
