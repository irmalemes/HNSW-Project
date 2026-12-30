package org.example;

public class SearchResult {

    private final Node node;
    private final double distance;

    public SearchResult(Node node, double distance) {
        this.node = node;
        this.distance = distance;
    }

    public Node getNode() {
        return node;
    }

    public double getDistance() {
        return distance;
    }

    @Override
    public String toString() {
        return "ID: " + node.getId()
                + ", udaljenost: " + distance;
    }
}
