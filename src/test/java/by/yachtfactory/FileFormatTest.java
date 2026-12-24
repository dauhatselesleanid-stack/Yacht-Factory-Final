package by.yachtfactory;

import by.yachtfactory.io.JsonFileHandler;
import by.yachtfactory.io.XmlDomHandler;
import by.yachtfactory.io.XmlSaxHandler;
import by.yachtfactory.io.XmlStaxHandler;
import by.yachtfactory.io.XmlValidator;
import by.yachtfactory.io.YachtTextFileHandler;
import by.yachtfactory.model.Yacht;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileFormatTest {
    @TempDir
    Path tempDirectory;

    @Test
    void readsAndWritesTxt() throws Exception {
        Path textPath = tempDirectory.resolve("yachts.txt");
        Path logPath = tempDirectory.resolve("errors.log");
        YachtTextFileHandler handler = new YachtTextFileHandler(logPath);
        List<Yacht> yachts = List.of(createYacht());
        handler.write(textPath, yachts);
        assertEquals(1, handler.read(textPath).size());
    }

    @Test
    void readsAndWritesXmlAndValidatesXsdAndDtd() throws Exception {
        Files.copy(Path.of("data/yachts.dtd"), tempDirectory.resolve("yachts.dtd"));
        Path xsdPath = tempDirectory.resolve("yachts.xsd");
        Files.copy(Path.of("data/yachts.xsd"), xsdPath);
        Path xmlPath = tempDirectory.resolve("yachts.xml");
        List<Yacht> yachts = List.of(createYacht());
        new XmlDomHandler().write(yachts, xmlPath);
        assertEquals(1, new XmlDomHandler().read(xmlPath).size());
        assertEquals(1, new XmlSaxHandler().read(xmlPath).size());
        assertEquals(1, new XmlStaxHandler().read(xmlPath).size());
        XmlValidator validator = new XmlValidator();
        validator.validateXsd(xmlPath, xsdPath);
        validator.validateDtd(xmlPath);
    }

    @Test
    void readsAndWritesJson() {
        Path jsonPath = tempDirectory.resolve("yachts.json");
        List<Yacht> yachts = List.of(createYacht());
        JsonFileHandler handler = new JsonFileHandler();
        handler.write(yachts, jsonPath);
        assertEquals(1, handler.read(jsonPath).size());
        assertEquals("Test Yacht", handler.read(jsonPath).get(0).getName());
    }

    @Test
    void writesDateAsFormattedStringInJson() throws Exception {
        Path jsonPath = tempDirectory.resolve("date.json");
        JsonFileHandler handler = new JsonFileHandler();
        handler.write(List.of(createYacht()), jsonPath);

        assertTrue(Files.readString(jsonPath).contains("2023-04-12"));
    }

    @Test
    void readsEmptyJsonList() throws Exception {
        Path jsonPath = tempDirectory.resolve("empty.json");
        Files.writeString(jsonPath, "[]");

        assertEquals(0, new JsonFileHandler().read(jsonPath).size());
    }

    private Yacht createYacht() {
        Yacht yacht = new Yacht();
        yacht.setId(1);
        yacht.setName("Test Yacht");
        yacht.setType("Motor");
        yacht.setHullMaterial("Steel");
        yacht.setLength(12.5);
        yacht.setWidth(4.2);
        yacht.setEnginePower(300);
        yacht.setMaxSpeed(30);
        yacht.setProductionDate(by.yachtfactory.io.YachtDataParser.parseDate("2023-04-12"));
        yacht.setPrice(150000);
        return yacht;
    }
}