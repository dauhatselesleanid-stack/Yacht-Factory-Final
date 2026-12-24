package by.yachtfactory.io;

import by.yachtfactory.model.Yacht;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class YachtTextFileHandler {
    private final Path errorLogPath;

    public YachtTextFileHandler(Path errorLogPath) {
        this.errorLogPath = errorLogPath;
    }

    public List<Yacht> read(Path path) {
        List<Yacht> yachts = new ArrayList<>();
        try {
            List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);
                if (line.isBlank()) {
                    continue;
                }
                try {
                    yachts.add(YachtDataParser.fromTextLine(line));
                } catch (RuntimeException exception) {
                    logError("Строка " + (i + 1) + ": " + line + " | " + exception.getMessage());
                }
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Не удалось прочитать TXT-файл: " + path, exception);
        }
        return yachts;
    }

    public void write(Path path, List<Yacht> yachts) {
        List<String> lines = new ArrayList<>();
        for (Yacht yacht : yachts) {
            lines.add(YachtDataParser.toTextLine(yacht));
        }
        try {
            Files.createDirectories(path.getParent());
            Files.write(path, lines, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            logError("Ошибка записи файла " + path + " | " + exception.getMessage());
            throw new IllegalStateException("Не удалось записать TXT-файл", exception);
        }
    }

    public void logError(String message) {
        try {
            if (errorLogPath.getParent() != null) {
                Files.createDirectories(errorLogPath.getParent());
            }
            Files.writeString(errorLogPath, message + System.lineSeparator(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException exception) {
            System.out.println(message);
        }
        System.out.println(message);
    }
}