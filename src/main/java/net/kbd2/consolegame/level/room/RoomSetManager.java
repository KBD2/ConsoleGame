package net.kbd2.consolegame.level.room;

import net.kbd2.consolegame.level.generation.QuadNode;
import net.kbd2.consolegame.util.RandUtil;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.File;
import java.io.IOException;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RoomSetManager {
    private final Document document;

    private final Map<String, RoomConfiguration> rooms = new HashMap<>();

    public RoomSetManager(File file) {
        try {
            DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            this.document = builder.parse(file);
        } catch (ParserConfigurationException | SAXException | IOException e) {
            throw new RuntimeException(e);
        }

        //this.document.getDocumentElement().normalize();
    }

    public void loadRooms() {
        Element set = this.document.getDocumentElement();
        if (!set.getTagName().equals("roomSet")) {
            throw new RuntimeException("Top element wasn't a roomSet!");
        }
        NodeList rooms = this.document.getElementsByTagName("room");
        if (rooms.getLength() == 0) {
            throw new RuntimeException("Empty room set!");
        }
        for (int i = 0; i < rooms.getLength(); i++) {
            Node node = rooms.item(i);
            RoomConfiguration configuration = new RoomConfiguration(node);
            this.rooms.put(configuration.id, configuration);
        }
    }

    public RoomConfiguration chooseConfiguration(QuadNode node) {
        List<RoomConfiguration> allowed = this.rooms.values().stream().filter(room -> room.getUnits() <= node.size).toList();
        return RandUtil.list(allowed);
    }
}
