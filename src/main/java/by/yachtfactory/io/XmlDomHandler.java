package by.yachtfactory.io;

import by.yachtfactory.model.Yacht;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;
import org.w3c.dom.DocumentType;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

public class XmlDomHandler {
    public void write(List<Yacht> yachts, Path path) {
        try {
            Files.createDirectories(path.getParent());
            DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            DocumentType documentType = builder.getDOMImplementation().createDocumentType("yachts", null, "yachts.dtd");
            Document document = builder.getDOMImplementation().createDocument(null, "yachts", documentType);
            Element root = document.getDocumentElement();
            for (Yacht yacht : yachts) {
                Element yachtElement = document.createElement("yacht");
                root.appendChild(yachtElement);
                Map<String, String> values = toMap(yacht);
                for (String field : YachtDataParser.FIELDS) {
                    Element element = document.createElement(field);
                    element.setTextContent(values.get(field));
                    yachtElement.appendChild(element);
                }
            }
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty(OutputKeys.DOCTYPE_SYSTEM, "yachts.dtd");
            transformer.transform(new DOMSource(document), new StreamResult(path.toFile()));
        } catch (Exception exception) {
            throw new IllegalStateException("Ошибка записи XML DOM", exception);
        }
    }

   public List<Yacht> read(Path path) {
    List<Yacht> yachts = new ArrayList<>();

    try {
        Document document = DocumentBuilderFactory.newInstance()
                .newDocumentBuilder()
                .parse(path.toFile());

        NodeList yachtNodes = document.getElementsByTagName("yacht");

        for (int i = 0; i < yachtNodes.getLength(); i++) {
            Element yachtElement = (Element) yachtNodes.item(i);

            Map<String, String> values = new LinkedHashMap<>();

            for (String field : YachtDataParser.FIELDS) {
                String value = yachtElement
                        .getElementsByTagName(field)
                        .item(0)
                        .getTextContent();

                values.put(field, value);
            }

            yachts.add(YachtDataParser.fromMap(values));
        }

    } catch (Exception exception) {
        throw new IllegalStateException("Ошибка чтения XML DOM", exception);
    }

    return yachts;
}

    private Map<String, String> toMap(Yacht yacht) {
        Map<String, String> values = new LinkedHashMap<>();
        values.put("id", String.valueOf(yacht.getId()));
        values.put("name", yacht.getName());
        values.put("type", yacht.getType());
        values.put("hullMaterial", yacht.getHullMaterial());
        values.put("length", String.valueOf(yacht.getLength()));
        values.put("width", String.valueOf(yacht.getWidth()));
        values.put("enginePower", String.valueOf(yacht.getEnginePower()));
        values.put("maxSpeed", String.valueOf(yacht.getMaxSpeed()));
        values.put("productionDate", YachtDataParser.formatDate(yacht.getProductionDate()));
        values.put("price", String.valueOf(yacht.getPrice()));
        return values;
    }
}