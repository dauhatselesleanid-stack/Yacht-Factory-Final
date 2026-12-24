package by.yachtfactory.io;

import by.yachtfactory.model.Yacht;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamReader;

public class XmlStaxHandler {
    public List<Yacht> read(Path path) {
        List<Yacht> yachts = new ArrayList<>();

        try {
            XMLStreamReader reader = XMLInputFactory.newFactory()
                    .createXMLStreamReader(
                            path.toUri().toString(),
                            java.nio.file.Files.newInputStream(path)
                    );

            Map<String, String> currentYacht = null;
            String currentField = null;
            StringBuilder content = new StringBuilder();

            while (reader.hasNext()) {
                int event = reader.next();

                if (event == XMLStreamConstants.START_ELEMENT) {
                    String name = reader.getLocalName();

                    if (name.equals("yacht")) {
                        currentYacht = new LinkedHashMap<>();
                    } else if (currentYacht != null) {
                        currentField = name;
                        content.setLength(0);
                    }

                } else if (event == XMLStreamConstants.CHARACTERS ||
                        event == XMLStreamConstants.CDATA) {

                    if (currentField != null) {
                        content.append(reader.getText());
                    }

                } else if (event == XMLStreamConstants.END_ELEMENT) {
                    String name = reader.getLocalName();

                    if (name.equals("yacht") && currentYacht != null) {
                        yachts.add(YachtDataParser.fromMap(currentYacht));
                        currentYacht = null;

                    } else if (currentYacht != null &&
                            currentField != null &&
                            name.equals(currentField)) {

                        currentYacht.put(currentField, content.toString());
                        currentField = null;
                    }
                }
            }

            reader.close();

        } catch (Exception exception) {
            throw new IllegalStateException("Ошибка чтения XML StAX", exception);
        }

        return yachts;
    }
}