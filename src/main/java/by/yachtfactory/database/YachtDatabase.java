package by.yachtfactory.database;

import by.yachtfactory.io.YachtTextFileHandler;
import by.yachtfactory.model.Yacht;
import by.yachtfactory.security.FileEncryptionService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class YachtDatabase {
    private static final YachtDatabase INSTANCE = new YachtDatabase();
    private Path dataDirectory = Path.of("data");
    private YachtTextFileHandler textFileHandler = new YachtTextFileHandler(dataDirectory.resolve("errors.log"));
    private FileEncryptionService encryptionService;

    private YachtDatabase() {
    }

    public static YachtDatabase getInstance() {
        return INSTANCE;
    }

    public void configure(Path dataDirectory, FileEncryptionService encryptionService) {
        this.dataDirectory = dataDirectory;
        this.textFileHandler = new YachtTextFileHandler(dataDirectory.resolve("errors.log"));
        this.encryptionService = encryptionService;
    }

    public synchronized List<Yacht> readYachts() {
        Path encryptedFile = dataDirectory.resolve("yachts.txt.enc");
        Path oldFile = dataDirectory.resolve("yachts.txt");

        if (Files.exists(encryptedFile)) {
            return readYachts(encryptedFile);
        }

        if (Files.exists(oldFile)) {
            List<Yacht> yachts = readYachts(oldFile);
            writeYachts(yachts, encryptedFile);
            try {
                Files.deleteIfExists(oldFile);
            } catch (IOException exception) {
                throw new IllegalStateException("Не удалось удалить старый TXT-файл", exception);
            }
            return yachts;
        }

        return new ArrayList<>();
    }

    public synchronized List<Yacht> readYachts(Path selectedFile) {
        if (!Files.exists(selectedFile)) {
            throw new IllegalStateException("Файл не найден: " + selectedFile);
        }

        if (!selectedFile.getFileName().toString().toLowerCase().endsWith(".enc")) {
            return textFileHandler.read(selectedFile);
        }

        Path temporaryFile = createTemporaryFile(".txt");
        try {
            encryptionService.decryptFile(selectedFile, temporaryFile);
            return textFileHandler.read(temporaryFile);
        } finally {
            deleteTemporaryFile(temporaryFile);
        }
    }

    public synchronized void writeYachts(List<Yacht> yachts) {
        writeYachts(yachts, dataDirectory.resolve("yachts.txt.enc"));
    }

    public synchronized void writeYachts(List<Yacht> yachts, Path selectedFile) {
        Path temporaryFile = createTemporaryFile(".txt");
        try {
            textFileHandler.write(temporaryFile, yachts);
            encryptionService.encryptFile(temporaryFile, selectedFile);
        } finally {
            deleteTemporaryFile(temporaryFile);
        }
    }

    public void logError(String message) {
        textFileHandler.logError(message);
    }

    public Path getDataDirectory() {
        return dataDirectory;
    }

    private Path createTemporaryFile(String suffix) {
        try {
            Files.createDirectories(dataDirectory);
            return Files.createTempFile(dataDirectory, "yacht-", suffix);
        } catch (IOException exception) {
            throw new IllegalStateException("Не удалось создать временный файл", exception);
        }
    }

    private void deleteTemporaryFile(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException exception) {
            throw new IllegalStateException("Не удалось удалить временный файл", exception);
        }
    }
}
