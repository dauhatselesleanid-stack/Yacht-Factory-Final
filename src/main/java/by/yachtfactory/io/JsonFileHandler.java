package by.yachtfactory.io;

import by.yachtfactory.model.Yacht;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.TimeZone;

public class JsonFileHandler {
    private final ObjectMapper mapper;

    public JsonFileHandler() {
        mapper = new ObjectMapper();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
        mapper.setDateFormat(dateFormat);
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    public void write(List<Yacht> yachts, Path path) {
        try {
            Files.createDirectories(path.getParent());
            mapper.writerWithDefaultPrettyPrinter().writeValue(path.toFile(), yachts);
        } catch (IOException exception) {
            throw new IllegalStateException("Ошибка записи JSON", exception);
        }
    }

    public List<Yacht> read(Path path) {
        try {
            return mapper.readValue(path.toFile(), new TypeReference<List<Yacht>>() {
            });
        } catch (IOException exception) {
            throw new IllegalStateException("Ошибка чтения JSON", exception);
        }
    }
}