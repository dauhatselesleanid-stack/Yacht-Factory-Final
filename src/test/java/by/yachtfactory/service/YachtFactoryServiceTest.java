package by.yachtfactory.service;

import by.yachtfactory.database.YachtDatabase;
import by.yachtfactory.io.YachtDataParser;
import by.yachtfactory.model.Yacht;
import by.yachtfactory.security.FileEncryptionService;
import by.yachtfactory.storage.ListYachtStorage;
import by.yachtfactory.storage.MapYachtStorage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class YachtFactoryServiceTest {
    @TempDir
    Path tempDirectory;

    private YachtFactoryService service;

    @BeforeEach
    void setUp() {
        YachtDatabase.getInstance().configure(
                tempDirectory,
                new FileEncryptionService(new SecretKeySpec(new byte[32], "AES"))
        );
        service = new YachtFactoryService(new ListYachtStorage(), new MapYachtStorage());
    }

    @Test
    void startsWithEmptyStorages() {
        assertTrue(service.getYachts().isEmpty());
        assertFalse(Files.exists(tempDirectory.resolve("yachts.txt.enc")));
    }

    @Test
    void addsYachtToBothStoragesWithoutSavingAutomatically() {
        service.add(createYacht(1, "First"));

        assertNotNull(service.get(1));
        assertEquals(1, service.getYachts().size());
        assertFalse(Files.exists(tempDirectory.resolve("yachts.txt.enc")));
    }

    @Test
    void updatesYachtInBothStoragesWithoutSavingAutomatically() {
        service.add(createYacht(1, "First"));
        service.update(createYacht(1, "Updated"));

        assertEquals("Updated", service.get(1).getName());
        assertEquals("Updated", service.getYachts().get(0).getName());
    }

    @Test
    void deletesYachtFromBothStoragesWithoutSavingAutomatically() {
        service.add(createYacht(1, "First"));

        assertTrue(service.delete(1));
        assertNull(service.get(1));
        assertTrue(service.getYachts().isEmpty());
        assertFalse(Files.exists(tempDirectory.resolve("yachts.txt.enc")));
    }

    @Test
    void replacesAllYachtsWithoutSavingAutomatically() {
        service.add(createYacht(1, "First"));
        service.replaceAll(List.of(createYacht(2, "Second"), createYacht(3, "Third")));

        assertNull(service.get(1));
        assertEquals(2, service.getYachts().size());
        assertEquals("Second", service.get(2).getName());
        assertFalse(Files.exists(tempDirectory.resolve("yachts.txt.enc")));
    }

    @Test
    void savesToAndLoadsFromSelectedTextFile() {
        Path selectedFile = tempDirectory.resolve("my-yachts.txt.enc");
        service.add(createYacht(9, "Saved"));
        service.saveToText(selectedFile);

        YachtFactoryService anotherService = new YachtFactoryService(
                new ListYachtStorage(), new MapYachtStorage()
        );
        anotherService.loadFromText(selectedFile);

        assertEquals(1, anotherService.getYachts().size());
        assertEquals("Saved", anotherService.get(9).getName());
        assertTrue(Files.exists(selectedFile));
    }

    private Yacht createYacht(int id, String name) {
        Yacht yacht = new Yacht();
        yacht.setId(id);
        yacht.setName(name);
        yacht.setType("Моторная");
        yacht.setHullMaterial("Сталь");
        yacht.setLength(12);
        yacht.setWidth(4);
        yacht.setEnginePower(300);
        yacht.setMaxSpeed(25);
        yacht.setProductionDate(YachtDataParser.parseDate("2023-04-12"));
        yacht.setPrice(100000);
        return yacht;
    }
}
