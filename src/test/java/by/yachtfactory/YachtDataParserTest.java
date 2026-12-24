package by.yachtfactory;

import by.yachtfactory.io.YachtDataParser;
import by.yachtfactory.model.Yacht;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class YachtDataParserTest {
    @Test
    void parsesTextLine() {
        Yacht yacht = YachtDataParser.fromTextLine("5;Test Yacht;Моторная;Сталь;12.5;4.0;300;28;2023-04-12;150000");
        assertEquals(5, yacht.getId());
        assertEquals("Test Yacht", yacht.getName());
        assertEquals(12.5, yacht.getLength(), 0.000001);
        assertEquals("2023-04-12", YachtDataParser.formatDate(yacht.getProductionDate()));
    }

    @Test
    void parsesMap() {
        Yacht yacht = YachtDataParser.fromMap(createFields());
        assertEquals("Test Yacht", yacht.getName());
        assertEquals(150000, yacht.getPrice(), 0.000001);
    }

    @Test
    void convertsYachtToTextLine() {
        Yacht yacht = YachtDataParser.fromMap(createFields());
        assertEquals("5;Test Yacht;Моторная;Сталь;12.5;4.0;300.0;28.0;2023-04-12;150000.0",
                YachtDataParser.toTextLine(yacht));
    }

    @Test
    void rejectsInvalidTextLine() {
        assertThrows(IllegalArgumentException.class,
                () -> YachtDataParser.fromTextLine("5;Test Yacht;Моторная;Сталь;0;4.0;300;28;2023-04-12;150000"));
    }

    @Test
    void rejectsWrongNumberOfFields() {
        assertThrows(IllegalArgumentException.class,
                () -> YachtDataParser.fromTextLine("5;Test Yacht;Моторная"));
    }

    @Test
    void rejectsMissingMapField() {
        Map<String, String> fields = createFields();
        fields.remove("price");
        assertThrows(IllegalArgumentException.class, () -> YachtDataParser.fromMap(fields));
    }

    @Test
    void rejectsInvalidDate() {
        Map<String, String> fields = createFields();
        fields.put("productionDate", "2023-15-40");
        assertThrows(IllegalArgumentException.class, () -> YachtDataParser.fromMap(fields));
    }

    private Map<String, String> createFields() {
        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("id", "5");
        fields.put("name", "Test Yacht");
        fields.put("type", "Моторная");
        fields.put("hullMaterial", "Сталь");
        fields.put("length", "12.5");
        fields.put("width", "4.0");
        fields.put("enginePower", "300");
        fields.put("maxSpeed", "28");
        fields.put("productionDate", "2023-04-12");
        fields.put("price", "150000");
        return fields;
    }
}
