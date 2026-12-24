package by.yachtfactory.io;

import by.yachtfactory.model.Yacht;
import by.yachtfactory.security.FileEncryptionService;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class YachtFileServiceTest {
    @TempDir
    Path tempDirectory;

    private YachtFileService service;
    private List<Yacht> yachts;

    @BeforeEach
    void setUp() throws Exception {
        Files.copy(Path.of("data/yachts.dtd"), tempDirectory.resolve("yachts.dtd"));
        Files.copy(Path.of("data/yachts.xsd"), tempDirectory.resolve("yachts.xsd"));
        service = new YachtFileService(
                tempDirectory,
                new FileEncryptionService(new SecretKeySpec(new byte[32], "AES"))
        );
        yachts = List.of(createYacht());
    }

    @Test
    void writesAndReadsEncryptedJson() {
        service.writeJson(yachts);
        assertEquals("Test Yacht", service.readJson().get(0).getName());
    }

    @Test
    void writesAndReadsEncryptedXmlUsingDom() {
        service.writeXml(yachts);
        assertEquals("Test Yacht", service.readXmlDom().get(0).getName());
    }

    @Test
    void readsEncryptedXmlUsingSax() {
        service.writeXml(yachts);
        assertEquals("Test Yacht", service.readXmlSax().get(0).getName());
    }

    @Test
    void readsEncryptedXmlUsingStax() {
        service.writeXml(yachts);
        assertEquals("Test Yacht", service.readXmlStax().get(0).getName());
    }

    @Test
    void validatesEncryptedXmlAfterDecryption() {
        service.writeXml(yachts);
        service.validateXsd();
        service.validateDtd();
    }


    @Test
    void writesAndReadsJsonUsingSelectedPaths() {
        Path selectedFile = tempDirectory.resolve("selected.json.enc");
        service.writeJson(yachts, selectedFile);
        assertEquals("Test Yacht", service.readJson(selectedFile).get(0).getName());
    }

    @Test
    void writesAndReadsXmlUsingSelectedPaths() {
        Path selectedFile = tempDirectory.resolve("selected.xml.enc");
        service.writeXml(yachts, selectedFile);
        assertEquals("Test Yacht", service.readXmlDom(selectedFile).get(0).getName());
    }

    @Test
    void readsPlainJsonSelectedByUser() throws Exception {
        Path selectedFile = tempDirectory.resolve("plain.json");
        new JsonFileHandler().write(yachts, selectedFile);
        assertEquals("Test Yacht", service.readJson(selectedFile).get(0).getName());
    }


    @Test
    void constructorDoesNotLoadOrMoveExistingFiles() throws Exception {
        Path plainJson = tempDirectory.resolve("yachts.json");
        new JsonFileHandler().write(yachts, plainJson);

        new YachtFileService(
                tempDirectory,
                new FileEncryptionService(new SecretKeySpec(new byte[32], "AES"))
        );

        assertTrue(Files.exists(plainJson));
        assertFalse(Files.exists(tempDirectory.resolve("yachts.json.enc")));
    }

    private Yacht createYacht() {
        Yacht yacht = new Yacht();
        yacht.setId(1);
        yacht.setName("Test Yacht");
        yacht.setType("Моторная");
        yacht.setHullMaterial("Сталь");
        yacht.setLength(12.5);
        yacht.setWidth(4.2);
        yacht.setEnginePower(300);
        yacht.setMaxSpeed(30);
        yacht.setProductionDate(YachtDataParser.parseDate("2023-04-12"));
        yacht.setPrice(150000);
        return yacht;
    }
}
