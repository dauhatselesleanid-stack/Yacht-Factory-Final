package by.yachtfactory.io;

import by.yachtfactory.builder.StandardYachtBuilder;
import by.yachtfactory.builder.YachtBuilder;
import by.yachtfactory.builder.YachtDirector;
import by.yachtfactory.model.Yacht;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TimeZone;

public final class YachtDataParser {
    public static final String[] FIELDS = {
            "id", "name", "type", "hullMaterial", "length", "width",
            "enginePower", "maxSpeed", "productionDate", "price"
    };

    private YachtDataParser() {
    }

    public static Yacht fromTextLine(String line) {
        String[] values = line.split(";", -1);
        if (values.length != FIELDS.length) {
            throw new IllegalArgumentException("Некорректное количество полей");
        }
        Map<String, String> fields = new LinkedHashMap<>();
        for (int i = 0; i < FIELDS.length; i++) {
            fields.put(FIELDS[i], values[i].trim());
        }
        return fromMap(fields);
    }

    public static Yacht fromMap(Map<String, String> fields) {
        return fromMap(fields, new StandardYachtBuilder());
    }

    public static Yacht fromMap(Map<String, String> fields, YachtBuilder builder) {
        for (String field : FIELDS) {
            if (!fields.containsKey(field) || fields.get(field) == null) {
                throw new IllegalArgumentException("Отсутствует поле: " + field);
            }
        }

        int id = Integer.parseInt(fields.get("id").trim());
        if (id <= 0) {
            throw new IllegalArgumentException("ID должен быть положительным числом");
        }
        return new YachtDirector(builder).createYacht(
                id,
                readText(fields.get("name"), "name"),
                readText(fields.get("type"), "type"),
                readText(fields.get("hullMaterial"), "hullMaterial"),
                readPositiveNumber(fields.get("length"), "length"),
                readPositiveNumber(fields.get("width"), "width"),
                readNonNegativeNumber(fields.get("enginePower"), "enginePower"),
                readPositiveNumber(fields.get("maxSpeed"), "maxSpeed"),
                parseDate(fields.get("productionDate")),
                readPositiveNumber(fields.get("price"), "price")
        );
    }

    public static String toTextLine(Yacht yacht) {
        return yacht.getId() + ";" + yacht.getName() + ";" + yacht.getType() + ";" +
                yacht.getHullMaterial() + ";" + yacht.getLength() + ";" + yacht.getWidth() + ";" +
                yacht.getEnginePower() + ";" + yacht.getMaxSpeed() + ";" +
                formatDate(yacht.getProductionDate()) + ";" + yacht.getPrice();
    }

    public static String formatDate(Date date) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        format.setLenient(false);
        format.setTimeZone(TimeZone.getTimeZone("UTC"));
        return format.format(date);
    }

    public static Date parseDate(String value) {
        try {
            return Date.from(LocalDate.parse(value.trim()).atStartOfDay().toInstant(ZoneOffset.UTC));
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("Некорректная дата: " + value);
        }
    }

    private static String readText(String value, String field) {
        String result = value == null ? "" : value.trim();
        if (result.isEmpty() || result.contains(";") || result.contains("\n") || result.contains("\r")) {
            throw new IllegalArgumentException("Некорректное поле: " + field);
        }
        return result;
    }

    private static double readPositiveNumber(String value, String field) {
        double number = Double.parseDouble(value.trim());
        if (!Double.isFinite(number) || number <= 0) {
            throw new IllegalArgumentException("Поле " + field + " должно быть положительным числом");
        }
        return number;
    }

    private static double readNonNegativeNumber(String value, String field) {
        double number = Double.parseDouble(value.trim());
        if (!Double.isFinite(number) || number < 0) {
            throw new IllegalArgumentException("Поле " + field + " должно быть неотрицательным числом");
        }
        return number;
    }
}