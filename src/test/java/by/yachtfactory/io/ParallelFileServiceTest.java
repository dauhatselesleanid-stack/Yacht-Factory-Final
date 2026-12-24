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
import static org.junit.jupiter.api.Assertions.assertTrue;

class ParallelFileServiceTest {
    @TempDir
    Path tempDirectory;

    private ParallelFileService parallelService;
    private List<Yacht> source;

    @BeforeEach
    void setUp() throws Exception {
        Files.copy(Path.of("data/yachts.dtd"), tempDirectory.resolve("yachts.dtd"));
        Files.copy(Path.of("data/yachts.xsd"), tempDirectory.resolve("yachts.xsd"));
        YachtFileService fileService = new YachtFileService(
                tempDirectory,
                new FileEncryptionService(new SecretKeySpec(new byte[32], "AES"))
        );
        parallelService = new ParallelFileService(fileService);
        source = List.of(createYacht());
    }

    @Test
    void writesJsonAndXmlInParallel() {
        parallelService.writeJsonAndXml(source);

        assertTrue(Files.exists(tempDirectory.resolve("yachts.json.enc")));
        assertTrue(Files.exists(tempDirectory.resolve("yachts.xml.enc")));
    }

    @Test
    void readsJsonAndXmlInParallel() {
        parallelService.writeJsonAndXml(source);
        ParallelFileService.ParallelReadResult result = parallelService.readJsonAndXml();

        assertEquals("Parallel Yacht", result.jsonYachts().get(0).getName());
        assertEquals("Parallel Yacht", result.xmlYachts().get(0).getName());
    }


    @Test
    void writesAndReadsSelectedJsonAndXmlFilesInParallel() {
        Path jsonPath = tempDirectory.resolve("chosen.json.enc");
        Path xmlPath = tempDirectory.resolve("chosen.xml.enc");

        parallelService.writeJsonAndXml(source, jsonPath, xmlPath);
        ParallelFileService.ParallelReadResult result = parallelService.readJsonAndXml(jsonPath, xmlPath);

        assertEquals("Parallel Yacht", result.jsonYachts().get(0).getName());
        assertEquals("Parallel Yacht", result.xmlYachts().get(0).getName());
        assertTrue(Files.exists(jsonPath));
        assertTrue(Files.exists(xmlPath));
    }

    private Yacht createYacht() {
        Yacht yacht = new Yacht();
        yacht.setId(3);
        yacht.setName("Parallel Yacht");
        yacht.setType("Парусная");
        yacht.setHullMaterial("Алюминий");
        yacht.setLength(14);
        yacht.setWidth(4);
        yacht.setEnginePower(120);
        yacht.setMaxSpeed(20);
        yacht.setProductionDate(YachtDataParser.parseDate("2022-05-10"));
        yacht.setPrice(210000);
        return yacht;
    }
}
