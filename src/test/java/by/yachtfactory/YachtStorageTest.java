package by.yachtfactory;

import by.yachtfactory.model.Yacht;
import by.yachtfactory.storage.ListYachtStorage;
import by.yachtfactory.storage.MapYachtStorage;
import java.util.Date;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class YachtStorageTest {
    @Test
    void listStorageSupportsAddUpdateAndDelete() {
        ListYachtStorage storage = new ListYachtStorage();
        Yacht yacht = createYacht(1);
        storage.add(yacht);
        assertNotNull(storage.get(1));
        yacht.setName("Updated");
        storage.update(yacht);
        assertEquals("Updated", storage.get(1).getName());
        assertEquals(1, storage.getAll().size());
        assertTrue(storage.delete(1));
        assertNull(storage.get(1));
    }

    @Test
    void mapStorageSupportsAddUpdateAndDelete() {
        MapYachtStorage storage = new MapYachtStorage();
        Yacht yacht = createYacht(2);
        storage.add(yacht);
        yacht.setName("Updated");
        storage.update(yacht);
        assertEquals("Updated", storage.get(2).getName());
        assertFalse(storage.delete(99));
    }

    private Yacht createYacht(int id) {
        Yacht yacht = new Yacht();
        yacht.setId(id);
        yacht.setName("Test");
        yacht.setType("Motor");
        yacht.setHullMaterial("Steel");
        yacht.setLength(12);
        yacht.setWidth(4);
        yacht.setEnginePower(300);
        yacht.setMaxSpeed(25);
        yacht.setProductionDate(new Date(0));
        yacht.setPrice(100000);
        return yacht;
    }
}