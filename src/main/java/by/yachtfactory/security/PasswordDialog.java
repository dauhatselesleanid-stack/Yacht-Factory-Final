package by.yachtfactory.security;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import javax.crypto.SecretKey;
import javax.swing.JPasswordField;
import javax.swing.JOptionPane;

public final class PasswordDialog {
    private PasswordDialog() {
    }

    public static SecretKey authenticateOrCreate(Path passwordFile) throws IOException {
        if (Files.exists(passwordFile)) {
            while (true) {
                JPasswordField passwordField = new JPasswordField(20);
                int result = JOptionPane.showConfirmDialog(
                        null, passwordField, "Введите пароль", JOptionPane.OK_CANCEL_OPTION
                );
                if (result != JOptionPane.OK_OPTION) {
                    return null;
                }
                char[] password = passwordField.getPassword();
                try {
                    return PasswordManager.authenticate(password, passwordFile);
                } catch (IllegalArgumentException exception) {
                    JOptionPane.showMessageDialog(null, "Неверный пароль");
                } finally {
                    Arrays.fill(password, '\0');
                }
            }
        }

        while (true) {
            JPasswordField firstField = new JPasswordField(20);
            int firstResult = JOptionPane.showConfirmDialog(
                    null, firstField, "Создайте пароль", JOptionPane.OK_CANCEL_OPTION
            );
            if (firstResult != JOptionPane.OK_OPTION) {
                return null;
            }

            char[] password = firstField.getPassword();
            JPasswordField secondField = new JPasswordField(20);
            int secondResult = JOptionPane.showConfirmDialog(
                    null, secondField, "Повторите пароль", JOptionPane.OK_CANCEL_OPTION
            );
            if (secondResult != JOptionPane.OK_OPTION) {
                Arrays.fill(password, '\0');
                return null;
            }

            char[] confirmation = secondField.getPassword();
            try {
                if (password.length == 0 || !Arrays.equals(password, confirmation)) {
                    JOptionPane.showMessageDialog(null, "Пароли не совпадают");
                } else {
                    return PasswordManager.create(password, passwordFile);
                }
            } finally {
                Arrays.fill(password, '\0');
                Arrays.fill(confirmation, '\0');
            }
        }
    }
}
