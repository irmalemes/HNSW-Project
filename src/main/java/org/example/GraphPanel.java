package org.example;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class GraphPanel extends JPanel {

    private List<Node> nodes = new ArrayList<>();
    private Set<Integer> highlighted = new HashSet<>();

    private double[] query;
    private int layer = 0;

    private final Set<Integer> visitedNodes =
            new HashSet<>();

    private int activeNode = -1;

    public GraphPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(800, 500));
    }

    public void setGraph(List<Node> nodes) {
        this.nodes = new ArrayList<>(nodes);
        this.highlighted.clear();
        this.query = null;
        this.layer = 0;
        repaint();
    }

    public void setLayer(int layer) {
        this.layer = layer;
        repaint();
    }

    public void setResults(
            double[] query,
            List<SearchResult> results) {

        this.query = query.clone();
        highlighted.clear();

        for (SearchResult result : results) {
            highlighted.add(
                    result.getNode().getId());
        }

        visitedNodes.clear();
        activeNode = -1;
        repaint();
    }

    private int screenX(double x) {
        return 35 + (int) (x * (getWidth() - 70));
    }

    private int screenY(double y) {
        return getHeight() - 35
                - (int) (y * (getHeight() - 70));
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        // Mreza u pozadini
        g2.setColor(new Color(235, 239, 245));

        for (int i = 0; i <= 10; i++) {

            double value = i / 10.0;

            g2.drawLine(
                    screenX(value), screenY(0),
                    screenX(value), screenY(1));

            g2.drawLine(
                    screenX(0), screenY(value),
                    screenX(1), screenY(value));
        }

        // Iscrtavanje stvarnih veza
        g2.setColor(new Color(175, 190, 210, 140));

        for (Node node : nodes) {

            if (node.getLevel() < layer) {
                continue;
            }

            double[] a = node.getVector();

            for (Node neighbor :
                    node.getNeighbors(layer)) {

                double[] b = neighbor.getVector();

                g2.drawLine(
                        screenX(a[0]),
                        screenY(a[1]),
                        screenX(b[0]),
                        screenY(b[1]));
            }
        }

        // Iscrtavanje cvorova
        int visibleNodes = 0;

        for (Node node : nodes) {

            if (node.getLevel() < layer) {
                continue;
            }

            visibleNodes++;

            double[] vector = node.getVector();

            int x = screenX(vector[0]);
            int y = screenY(vector[1]);

            boolean selected =
                    highlighted.contains(node.getId());

            int radius = selected ? 7 : 4;

            if (node.getId() == activeNode) {

                g2.setColor(new Color(145, 70, 200));

            } else if (selected) {

                g2.setColor(new Color(35, 160, 100));

            } else if (visitedNodes.contains(node.getId())) {

                g2.setColor(new Color(240, 155, 35));

            } else {

                g2.setColor(new Color(50, 110, 190));
            }

            g2.fillOval(
                    x - radius, y - radius,
                    radius * 2, radius * 2);

            if (selected || nodes.size() <= 50) {

                g2.setColor(Color.DARK_GRAY);

                g2.drawString(
                        String.valueOf(node.getId()),
                        x + 8, y - 5);
            }
        }

        // Prikaz upita
        if (query != null) {

            int x = screenX(query[0]);
            int y = screenY(query[1]);

            g2.setColor(Color.RED);

            g2.fillOval(x - 8, y - 8, 16, 16);
            g2.drawString("UPIT", x + 12, y - 8);
        }

        g2.setColor(Color.DARK_GRAY);

        g2.drawString(
                "Sloj: " + layer
                        + " | Broj cvorova: " + visibleNodes,
                15, 20);

        g2.dispose();
    }

    public void startAnimation(double[] query) {

        this.query = query.clone();

        visitedNodes.clear();
        highlighted.clear();

        activeNode = -1;

        visitedNodes.clear();
        activeNode = -1;

        repaint();
    }

    public double toVectorX(int x) {

        double value =
                (x - 35.0) / Math.max(1, getWidth() - 70);

        return Math.max(0, Math.min(1, value));
    }

    public double toVectorY(int y) {

        double value =
                (getHeight() - 35.0 - y)
                        / Math.max(1, getHeight() - 70);

        return Math.max(0, Math.min(1, value));
    }

    public void showStep(SearchStep step) {

        if (layer != step.layer()) {
            visitedNodes.clear();
        }

        layer = step.layer();

        activeNode = step.node().getId();

        visitedNodes.add(activeNode);

        repaint();
    }

    public void finishAnimation(
            double[] query,
            List<SearchResult> results) {

        activeNode = -1;
        layer = 0;

        setResults(query, results);
    }
}
