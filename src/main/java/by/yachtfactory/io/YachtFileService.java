package by.yachtfactory.io;

import by.yachtfactory.model.Yacht;
import by.yachtfactory.security.FileEncryptionService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

public class YachtFileService {
    private final Path dataDirectory;
    private final FileEncryptionService encryptionService;
    private final JsonFileHandler jsonHandler = new JsonFileHandler();
    private final XmlDomHandler domHandler = new XmlDomHandler();
    private final XmlSaxHandler saxHandler = new XmlSaxHandler();
    private final XmlStaxHandler staxHandler = new XmlStaxHandler();
    private final XmlValidator xmlValidator = new XmlValidator();

    public YachtFileService(Path dataDirectory, FileEncryptionService encryptionService) {
        this.dataDirectory = dataDirectory;
        this.encryptionService = encryptionService;
    }

    public void writeJson(List<Yacht> yachts) {
        writeJson(yachts, dataDirectory.resolve("yachts.json.enc"));
    }

    public void writeJson(List<Yacht> yachts, Path selectedFile) {
        Path temporaryFile = createTemporaryFile(".json");
        try {
            jsonHandler.write(yachts, temporaryFile);
            encryptionService.encryptFile(temporaryFile, selectedFile);
        } finally {
            deleteTemporaryFile(temporaryFile);
        }
    }

    public List<Yacht> readJson() {
        return readJson(dataDirectory.resolve("yachts.json.enc"));
    }

    public List<Yacht> readJson(Path selectedFile) {
        Path temporaryFile = createTemporaryFile(".json");
        try {
            prepareInput(selectedFile, temporaryFile);
            return jsonHandler.read(temporaryFile);
        } finally {
            deleteTemporaryFile(temporaryFile);
        }
    }

    public void writeXml(List<Yacht> yachts) {
        writeXml(yachts, dataDirectory.resolve("yachts.xml.enc"));
    }

    public void writeXml(List<Yacht> yachts, Path selectedFile) {
        Path temporaryFile = createTemporaryFile(".xml");
        try {
            domHandler.write(yachts, temporaryFile);
            encryptionService.encryptFile(temporaryFile, selectedFile);
        } finally {
            deleteTemporaryFile(temporaryFile);
        }
    }

    public List<Yacht> readXmlDom() {
        return readXmlDom(dataDirectory.resolve("yachts.xml.enc"));
    }

    public List<Yacht> readXmlDom(Path selectedFile) {
        return readXml(selectedFile, domHandler::read);
    }

    public List<Yacht> readXmlSax() {
        return readXmlSax(dataDirectory.resolve("yachts.xml.enc"));
    }

    public List<Yacht> readXmlSax(Path selectedFile) {
        return readXml(selectedFile, saxHandler::read);
    }

    public List<Yacht> readXmlStax() {
        return readXmlStax(dataDirectory.resolve("yachts.xml.enc"));
    }

    public List<Yacht> readXmlStax(Path selectedFile) {
        return readXml(selectedFile, staxHandler::read);
    }

    public void validateXsd() {
        validateXsd(dataDirectory.resolve("yachts.xml.enc"));
    }

    public void validateXsd(Path selectedFile) {
        Path temporaryFile = createTemporaryFile(".xml");
        try {
            prepareInput(selectedFile, temporaryFile);
            xmlValidator.validateXsd(temporaryFile, dataDirectory.resolve("yachts.xsd"));
        } finally {
            deleteTemporaryFile(temporaryFile);
        }
    }

    public void validateDtd() {
        validateDtd(dataDirectory.resolve("yachts.xml.enc"));
    }

    public void validateDtd(Path selectedFile) {
        Path temporaryFile = createTemporaryFile(".xml");
        try {
            prepareInput(selectedFile, temporaryFile);
            xmlValidator.validateDtd(temporaryFile);
        } finally {
            deleteTemporaryFile(temporaryFile);
        }
    }

    private List<Yacht> readXml(Path selectedFile, Function<Path, List<Yacht>> reader) {
        Path temporaryFile = createTemporaryFile(".xml");
        try {
            prepareInput(selectedFile, temporaryFile);
            return reader.apply(temporaryFile);
        } finally {
            deleteTemporaryFile(temporaryFile);
        }
    }

    private void prepareInput(Path selectedFile, Path temporaryFile) {
        if (!Files.exists(selectedFile)) {
            throw new IllegalStateException("Файл не найден: " + selectedFile);
        }
        if (selectedFile.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".enc")) {
            encryptionService.decryptFile(selectedFile, temporaryFile);
        } else {
            try {
                Files.copy(selectedFile, temporaryFile, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException exception) {
                throw new IllegalStateException("Не удалось прочитать файл: " + selectedFile, exception);
            }
        }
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
