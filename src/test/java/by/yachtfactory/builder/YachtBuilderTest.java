package by.yachtfactory.builder;

import by.yachtfactory.io.YachtDataParser;
import by.yachtfactory.model.Yacht;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class YachtBuilderTest {
    @Test
    void buildsYachtWithAllFields() {
        Date date = YachtDataParser.parseDate("2024-05-12");
        Yacht yacht = new StandardYachtBuilder()
                .id(7)
                .name("North Star")
                .type("Парусная")
                .hullMaterial("Алюминий")
                .length(14.5)
                .width(4.5)
                .enginePower(100)
                .maxSpeed(22)
                .productionDate(date)
                .price(250000)
                .build();

        assertNotNull(yacht);
        assertEquals(7, yacht.getId());
        assertEquals("North Star", yacht.getName());
        assertEquals("Парусная", yacht.getType());
        assertEquals("Алюминий", yacht.getHullMaterial());
        assertEquals(14.5, yacht.getLength(), 0.000001);
        assertEquals(4.5, yacht.getWidth(), 0.000001);
        assertEquals(100, yacht.getEnginePower(), 0.000001);
        assertEquals(22, yacht.getMaxSpeed(), 0.000001);
        assertEquals(date, yacht.getProductionDate());
        assertEquals(250000, yacht.getPrice(), 0.000001);
    }

    @Test
    void parserBuildsYachtWithProvidedBuilder() {
        Map<String, String> values = new LinkedHashMap<>();
        values.put("id", "9");
        values.put("name", "Builder Yacht");
        values.put("type", "Моторная");
        values.put("hullMaterial", "Стеклопластик");
        values.put("length", "13.5");
        values.put("width", "4.4");
        values.put("enginePower", "300");
        values.put("maxSpeed", "28");
        values.put("productionDate", "2023-06-15");
        values.put("price", "210000");

        Yacht yacht = YachtDataParser.fromMap(values, new StandardYachtBuilder());

        assertEquals(9, yacht.getId());
        assertEquals("Builder Yacht", yacht.getName());
        assertEquals(210000, yacht.getPrice(), 0.000001);
    }

    @Test
    void directorBuildsYacht() {
        Yacht yacht = new YachtDirector(new StandardYachtBuilder()).createYacht(
                8, "Sea Wind", "Моторная", "Сталь", 16, 5, 400, 30,
                YachtDataParser.parseDate("2022-01-10"), 300000
        );

        assertEquals(8, yacht.getId());
        assertEquals("Sea Wind", yacht.getName());
        assertEquals(300000, yacht.getPrice(), 0.000001);
    }
}
