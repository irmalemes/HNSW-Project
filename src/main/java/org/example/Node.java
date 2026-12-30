package org.example;

import java.util.ArrayList;
import java.util.List;

public class Node {

    private final int id;
    private final double[] vector;
    private final int level;

    // Lista susjeda za svaki sloj grafa
    private final List<List<Node>> neighbors;

    public Node(int id, double[] vector, int level) {
        this.id = id;
        this.vector = vector.clone();
        this.level = level;

        neighbors = new ArrayList<>();

        // Kreiranje liste susjeda za svaki sloj
        for (int i = 0; i <= level; i++) {
            neighbors.add(new ArrayList<>());
        }
    }

    public int getId() {
        return id;
    }

    public double[] getVector() {
        return vector.clone();
    }

    public int getLevel() {
        return level;
    }

    public List<Node> getNeighbors(int layer) {
        return neighbors.get(layer);
    }

    public void addNeighbor(Node node, int layer) {
        if (node != this &&
                !neighbors.get(layer).contains(node)) {
            neighbors.get(layer).add(node);
        }
    }

    public void removeNeighbor(Node node, int layer) {
        neighbors.get(layer).remove(node);
    }

    public double distanceTo(double[] query) {
        return Distance.euclidean(vector, query);
    }
}
