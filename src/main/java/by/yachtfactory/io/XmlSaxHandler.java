package by.yachtfactory.io;

import by.yachtfactory.model.Yacht;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.xml.parsers.SAXParserFactory;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.DefaultHandler;

public class XmlSaxHandler {
    public List<Yacht> read(Path path) {
        try {
            SAXParserFactory factory = SAXParserFactory.newInstance();
            factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);

            YachtSaxContentHandler handler = new YachtSaxContentHandler();

            factory.newSAXParser().parse(path.toFile(), handler);

            return handler.getYachts();

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Ошибка чтения XML SAX: " + exception.getMessage(),
                    exception
            );
        }
    }

    private static class YachtSaxContentHandler extends DefaultHandler {
        private final List<Yacht> yachts = new ArrayList<>();
        private Map<String, String> currentYacht;
        private String currentField;
        private StringBuilder content;

        @Override
        public void startElement(String uri, String localName, String qName, Attributes attributes) {
            if (qName.equals("yacht")) {
                currentYacht = new LinkedHashMap<>();
            } else if (currentYacht != null) {
                currentField = qName;
                content = new StringBuilder();
            }
        }

        @Override
        public void characters(char[] ch, int start, int length) {
            if (content != null) {
                content.append(ch, start, length);
            }
        }

        @Override
        public void endElement(String uri, String localName, String qName) {
            if (qName.equals("yacht") && currentYacht != null) {
                yachts.add(YachtDataParser.fromMap(currentYacht));
                currentYacht = null;
            } else if (currentYacht != null && currentField != null && qName.equals(currentField)) {
                currentYacht.put(currentField, content.toString());
                currentField = null;
                content = null;
            }
        }

        public List<Yacht> getYachts() {
            return yachts;
        }
    }
}