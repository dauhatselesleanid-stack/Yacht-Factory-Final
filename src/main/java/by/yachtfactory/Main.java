package by.yachtfactory;

import by.yachtfactory.database.YachtDatabase;
import by.yachtfactory.io.YachtFileService;
import by.yachtfactory.security.FileEncryptionService;
import by.yachtfactory.security.PasswordDialog;
import by.yachtfactory.service.YachtFactoryService;
import by.yachtfactory.storage.ListYachtStorage;
import by.yachtfactory.storage.MapYachtStorage;
import by.yachtfactory.ui.YachtFactoryWindow;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.crypto.SecretKey;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                Path dataDirectory = Path.of("data");
                Files.createDirectories(dataDirectory);
                SecretKey key = PasswordDialog.authenticateOrCreate(dataDirectory.resolve("password.dat"));
                if (key == null) {
                    return;
                }

                FileEncryptionService encryptionService = new FileEncryptionService(key);
                YachtDatabase database = YachtDatabase.getInstance();
                database.configure(dataDirectory, encryptionService);

                YachtFactoryService service = new YachtFactoryService(
                        new ListYachtStorage(),
                        new MapYachtStorage()
                );

                YachtFileService fileService = new YachtFileService(dataDirectory, encryptionService);
                new YachtFactoryWindow(service, fileService).setVisible(true);
            } catch (Exception exception) {
                JOptionPane.showMessageDialog(
                        null,
                        exception.getMessage(),
                        "Ошибка запуска",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}
