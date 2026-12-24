package by.yachtfactory.security;

import java.nio.file.Path;
import java.util.Arrays;
import javax.crypto.SecretKey;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PasswordManagerTest {
    @TempDir
    Path tempDirectory;

    @Test
    void createsAndAuthenticatesPassword() throws Exception {
        Path file = tempDirectory.resolve("password.dat");
        char[] password = "yacht-password".toCharArray();

        SecretKey firstKey = PasswordManager.create(password, file);
        SecretKey secondKey = PasswordManager.authenticate(password, file);

        assertArrayEquals(firstKey.getEncoded(), secondKey.getEncoded());
    }

    @Test
    void rejectsWrongPassword() throws Exception {
        Path file = tempDirectory.resolve("password.dat");
        PasswordManager.create("correct".toCharArray(), file);

        assertThrows(IllegalArgumentException.class,
                () -> PasswordManager.authenticate("wrong".toCharArray(), file));
    }

    @Test
    void doesNotStorePasswordAsPlainText() throws Exception {
        Path file = tempDirectory.resolve("password.dat");
        PasswordManager.create("secret-value".toCharArray(), file);

        assertFalse(java.nio.file.Files.readString(file).contains("secret-value"));
    }

    @Test
    void createsDifferentEncryptionKeysForDifferentPasswordFiles() throws Exception {
        Path first = tempDirectory.resolve("first.dat");
        Path second = tempDirectory.resolve("second.dat");
        SecretKey firstKey = PasswordManager.create("same-password".toCharArray(), first);
        SecretKey secondKey = PasswordManager.create("same-password".toCharArray(), second);

        org.junit.jupiter.api.Assertions.assertFalse(
                Arrays.equals(firstKey.getEncoded(), secondKey.getEncoded())
        );
    }
}
