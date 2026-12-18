package net.kbd2.consolegame.level.room;

import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.util.*;

public class RoomConfiguration {
    public final String id;

    private final int units;

    private int width = 16;
    private int height = 10;

    private List<String> rows;

    RoomConfiguration(Node node) {
        this.id = node.getAttributes().getNamedItem("id").getNodeValue();
        if (this.id == null) throw new RuntimeException("Room does not have an id attribute!");
        try {
            Map<String, Node> roomComponents = mapNode(node);

            Node generation = roomComponents.get("generation");
            this.units = Integer.parseInt(generation.getAttributes().getNamedItem("units").getNodeValue());

            Node contents = roomComponents.get("contents");
            Map<String, Node> contentsComponents = mapNode(contents);
            Node layout = contentsComponents.get("layout");
            String rawLayout = getNodeTextContents(layout);
            this.rows = Arrays.stream(rawLayout.split("\n")).toList();
            this.rows = this.rows.subList(1, this.rows.size() - 1);
            Optional<String> longest = this.rows.stream().max(Comparator.comparingInt(String::length));
            if (longest.isEmpty()) throw new RuntimeException("Empty layout!");
            this.width = longest.get().length();
            this.height = this.rows.size();
        } catch (Exception e) {
            throw new RuntimeException("Error parsing room " + this.id + ": " + e.getMessage());
        }
    }

    private Map<String, Node> mapNode(Node node) {
        Map<String, Node> children = new HashMap<>();
        NodeList parts = node.getChildNodes();
        for (int i = 0; i < parts.getLength(); i++) {
            Node part = parts.item(i);
            children.put(part.getNodeName(), part);
        }
        return children;
    }

    private String getNodeTextContents(Node node) {
        return node.getFirstChild().getNodeValue();
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public int getUnits() {
        return this.units;
    }

    public char getCharacter(int x, int y) {
        return this.rows.get(y).charAt(x);
    }
}