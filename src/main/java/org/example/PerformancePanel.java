package org.example;

import javax.swing.*;
import java.awt.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

public class PerformancePanel extends JPanel {

    private final List<double[]> results =
            new ArrayList<>();

    private final boolean recallChart;

    public PerformancePanel(boolean recallChart) {

        this.recallChart = recallChart;

        setBackground(Color.WHITE);

        setPreferredSize(new Dimension(650, 320));

        loadResults();
    }

    private void loadResults() {

        try {

            List<String> lines = Files.readAllLines(
                    Path.of("benchmark_results.csv"));

            TreeMap<Integer, double[]> latest =
                    new TreeMap<>();

            for (int i = 1; i < lines.size(); i++) {

                String[] row = lines.get(i).split(",");

                if (row.length < 13) {
                    continue;
                }

                int n = Integer.parseInt(row[0]);
                int dimension = Integer.parseInt(row[1]);
                int k = Integer.parseInt(row[2]);
                int m = Integer.parseInt(row[3]);
                int efConstruction =
                        Integer.parseInt(row[4]);

                // Prikazujemo samo isti eksperiment
                if (n != 10000 || dimension != 32 ||
                        k != 10 || m != 16 ||
                        efConstruction != 100) {
                    continue;
                }

                int ef = Integer.parseInt(row[5]);

                double brute =
                        Double.parseDouble(row[7]);

                double hnsw =
                        Double.parseDouble(row[8]);

                double recall =
                        Double.parseDouble(row[10]);

                latest.put(ef, new double[]{
                        ef, brute, hnsw, recall
                });
            }

            results.addAll(latest.values());

        } catch (Exception e) {

            System.err.println(
                    "CSV greska: " + e.getMessage());
        }
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        if (results.isEmpty()) {

            g2.drawString(
                    "Nema dostupnih benchmark rezultata.",
                    30, 40);

            g2.dispose();
            return;
        }

        int left = 65;
        int top = 55;
        int bottom = getHeight() - 55;
        int right = getWidth() - 25;

        int width = right - left;
        int height = bottom - top;

        double max = recallChart ? 100 : 0;

        if (!recallChart) {

            for (double[] row : results) {
                max = Math.max(max,
                        Math.max(row[1], row[2]));
            }

            max *= 1.15;
        }

        if (max <= 0) {
            max = 1;
        }

        g2.setFont(new Font(
                "SansSerif", Font.BOLD, 16));

        g2.setColor(new Color(35, 45, 60));

        g2.drawString(recallChart
                        ? "Recall@10 (%)"
                        : "Vrijeme pretrage (ms)",
                left, 25);

        g2.setFont(new Font(
                "SansSerif", Font.PLAIN, 11));

        // Horizontalna mreza
        for (int i = 0; i <= 5; i++) {

            int y = bottom - i * height / 5;

            g2.setColor(new Color(230, 235, 240));

            g2.drawLine(left, y, right, y);

            g2.setColor(Color.DARK_GRAY);

            g2.drawString(String.format(
                            "%.1f", max * i / 5),
                    15, y + 4);
        }

        int groupWidth = width / results.size();

        int barWidth = Math.max(1,
                Math.min(40, groupWidth / 3));

        for (int i = 0; i < results.size(); i++) {

            double[] row = results.get(i);

            int center = left + i * groupWidth
                    + groupWidth / 2;

            if (recallChart) {

                int h = (int) (row[3] / max * height);

                g2.setColor(new Color(35, 160, 100));

                g2.fillRect(
                        center - barWidth / 2,
                        bottom - h, barWidth, h);

                g2.setColor(Color.DARK_GRAY);

                g2.drawString(String.format(
                                "%.1f%%", row[3]),
                        center - 20, bottom - h - 5);

            } else {

                int bruteHeight =
                        (int) (row[1] / max * height);

                int hnswHeight =
                        (int) (row[2] / max * height);

                g2.setColor(new Color(145, 155, 170));

                g2.fillRect(
                        center - barWidth - 2,
                        bottom - bruteHeight,
                        barWidth, bruteHeight);

                g2.setColor(new Color(50, 110, 190));

                g2.fillRect(
                        center + 2,
                        bottom - hnswHeight,
                        barWidth, hnswHeight);
            }

            g2.setColor(Color.DARK_GRAY);

            g2.drawString(
                    String.valueOf((int) row[0]),
                    center - 10, bottom + 18);
        }

        g2.setColor(Color.DARK_GRAY);

        g2.drawLine(left, top, left, bottom);
        g2.drawLine(left, bottom, right, bottom);

        g2.drawString("efSearch",
                left + width / 2 - 20,
                bottom + 38);

        if (!recallChart) {

            g2.setColor(new Color(145, 155, 170));
            g2.fillRect(right - 200, 33, 12, 12);

            g2.setColor(Color.DARK_GRAY);
            g2.drawString("Brute Force",
                    right - 182, 44);

            g2.setColor(new Color(50, 110, 190));
            g2.fillRect(right - 90, 33, 12, 12);

            g2.setColor(Color.DARK_GRAY);
            g2.drawString("HNSW", right - 72, 44);
        }

        g2.dispose();
    }
}
