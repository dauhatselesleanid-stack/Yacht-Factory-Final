package by.yachtfactory.database;

import by.yachtfactory.io.YachtDataParser;
import by.yachtfactory.model.Yacht;
import by.yachtfactory.security.FileEncryptionService;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class YachtDatabaseTest {
    @TempDir
    Path tempDirectory;

    @Test
    void returnsSameSingletonInstance() {
        assertSame(YachtDatabase.getInstance(), YachtDatabase.getInstance());
    }

    @Test
    void writesAndReadsEncryptedTextData() {
        YachtDatabase database = configureDatabase();
        List<Yacht> yachts = List.of(createYacht());

        database.writeYachts(yachts);
        List<Yacht> loaded = database.readYachts();

        assertEquals(1, loaded.size());
        assertEquals("Database Yacht", loaded.get(0).getName());
        assertTrue(Files.exists(tempDirectory.resolve("yachts.txt.enc")));
        assertFalse(Files.exists(tempDirectory.resolve("yachts.tmp.txt")));
    }

    @Test
    void migratesPlainTextFileToEncryptedFile() throws Exception {
        YachtDatabase database = configureDatabase();
        Files.writeString(tempDirectory.resolve("yachts.txt"),
                "4;Old Yacht;Моторная;Сталь;10;3;200;20;2020-01-01;100000");

        List<Yacht> loaded = database.readYachts();

        assertEquals(1, loaded.size());
        assertTrue(Files.exists(tempDirectory.resolve("yachts.txt.enc")));
        assertFalse(Files.exists(tempDirectory.resolve("yachts.txt")));
    }

    private YachtDatabase configureDatabase() {
        YachtDatabase database = YachtDatabase.getInstance();
        database.configure(tempDirectory,
                new FileEncryptionService(new SecretKeySpec(new byte[32], "AES")));
        return database;
    }

    private Yacht createYacht() {
        Yacht yacht = new Yacht();
        yacht.setId(5);
        yacht.setName("Database Yacht");
        yacht.setType("Парусная");
        yacht.setHullMaterial("Алюминий");
        yacht.setLength(13);
        yacht.setWidth(4);
        yacht.setEnginePower(100);
        yacht.setMaxSpeed(20);
        yacht.setProductionDate(YachtDataParser.parseDate("2022-02-02"));
        yacht.setPrice(200000);
        return yacht;
    }
}
