package org.example;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Random;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Locale;

public class HNSWVisualizer extends JFrame {

    private final JTextField nField =
            new JTextField("100", 6);

    private final JTextField mField =
            new JTextField("4", 5);

    private final JTextField efConstructionField =
            new JTextField("100", 5);

    private final JTextField efSearchField =
            new JTextField("50", 5);

    private final JTextField kField =
            new JTextField("5", 5);
    private final JButton chartsButton =
            new JButton("Grafikoni");

    private final JTextField xField =
            new JTextField("0.5", 5);

    private final JTextField yField =
            new JTextField("0.5", 5);

    private final JComboBox<Integer> layerBox =
            new JComboBox<>();

    private final JTextArea output =
            new JTextArea(10, 30);

    private final GraphPanel graphPanel =
            new GraphPanel();
    private final JButton animationButton =
            new JButton("Animiraj pretragu");

    private final JButton buildButton =
            new JButton("Izgradi graf");

    private final JButton searchButton =
            new JButton("Pokreni pretragu");

    private final JButton randomButton =
            new JButton("Nasumicni upit");

    private HNSW hnsw;
    private List<Node> dataset;

    public HNSWVisualizer() {

        setTitle("HNSW - Hierarchical Navigable Small World");

        setSize(1200, 800);

        setMinimumSize(new Dimension(1000, 700));

        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(8, 8));

        JPanel controls =
                new JPanel(new GridLayout(4, 1));

        JPanel parameters =
                new JPanel(new FlowLayout());

        parameters.add(new JLabel("N:"));
        parameters.add(nField);

        parameters.add(new JLabel("M:"));
        parameters.add(mField);

        parameters.add(new JLabel("efConstruction:"));
        parameters.add(efConstructionField);

        parameters.add(new JLabel("efSearch:"));
        parameters.add(efSearchField);

        parameters.add(new JLabel("k:"));
        parameters.add(kField);

        JPanel queryPanel =
                new JPanel(new FlowLayout());

        queryPanel.add(new JLabel("Upit X:"));
        queryPanel.add(xField);

        queryPanel.add(new JLabel("Upit Y:"));
        queryPanel.add(yField);

        queryPanel.add(new JLabel("Sloj:"));
        layerBox.setPreferredSize(new Dimension(65, 28));
        queryPanel.add(layerBox);

        JPanel buttons =
                new JPanel(new FlowLayout());

        buttons.add(buildButton);
        buttons.add(searchButton);
        buttons.add(randomButton);
        buttons.add(animationButton);
        buttons.add(chartsButton);

        chartsButton.addActionListener(
                e -> showCharts());

        controls.add(parameters);
        controls.add(queryPanel);
        controls.add(buttons);

        JPanel legend = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 20, 5));

        legend.add(legendItem(
                "Cvorovi", new Color(50, 110, 190)));

        legend.add(legendItem(
                "Obradjeni", new Color(240, 155, 35)));

        legend.add(legendItem(
                "Aktivni", new Color(145, 70, 200)));

        legend.add(legendItem(
                "Rezultati", new Color(35, 160, 100)));

        legend.add(legendItem(
                "Upit", Color.RED));

        controls.add(legend);

        add(controls, BorderLayout.NORTH);
        add(graphPanel, BorderLayout.CENTER);

        output.setEditable(false);

        output.setBackground(new Color(245, 247, 250));

        output.setForeground(new Color(35, 45, 60));

        output.setMargin(new Insets(10, 10, 10, 10));

        output.setFont(new Font(
                Font.MONOSPACED, Font.PLAIN, 13));

        JScrollPane scroll =
                new JScrollPane(output);

        scroll.setPreferredSize(
                new Dimension(1000, 210));

        add(scroll, BorderLayout.SOUTH);

        buildButton.addActionListener(
                e -> buildGraph());

        searchButton.addActionListener(
                e -> search());

        randomButton.addActionListener(e -> {

            Random random = new Random();

            xField.setText(String.format(
                    java.util.Locale.US,
                    "%.4f", random.nextDouble()));

            yField.setText(String.format(
                    java.util.Locale.US,
                    "%.4f", random.nextDouble()));
        });

        layerBox.addActionListener(e -> {

            Integer selected =
                    (Integer) layerBox.getSelectedItem();

            if (selected != null) {
                graphPanel.setLayer(selected);
            }
        });

        searchButton.setEnabled(false);

        output.setText(
                "Unesite parametre i izgradite graf.");

        animationButton.addActionListener(
                e -> animateSearch());

        animationButton.setEnabled(false);

        graphPanel.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {

                if (hnsw == null ||
                        !searchButton.isEnabled()) {
                    return;
                }

                double x = graphPanel.toVectorX(e.getX());
                double y = graphPanel.toVectorY(e.getY());

                xField.setText(String.format(
                        Locale.US, "%.4f", x));

                yField.setText(String.format(
                        Locale.US, "%.4f", y));

                search();
            }
        });
    }

    private void buildGraph() {

        try {

            int n = Integer.parseInt(
                    nField.getText().trim());

            int m = Integer.parseInt(
                    mField.getText().trim());

            int ef = Integer.parseInt(
                    efConstructionField.getText().trim());

            if (n < 1 || n > 2000 ||
                    m < 2 || m > 64 ||
                    ef < m || ef > 2000) {

                throw new IllegalArgumentException(
                        "N: 1-2000, M: 2-64, "
                                + "efConstruction: M-2000.");
            }

            buildButton.setEnabled(false);
            searchButton.setEnabled(false);
            animationButton.setEnabled(false);

            output.setText("Izgradnja grafa...");

            SwingWorker<HNSW, Void> worker =
                    new SwingWorker<>() {

                        private List<Node> generated;
                        private double buildTime;

                        @Override
                        protected HNSW doInBackground() {

                            generated =
                                    DatasetGenerator.generate(
                                            n, 2, 42);

                            HNSW index = new HNSW(m, ef);

                            long start = System.nanoTime();

                            for (Node node : generated) {

                                index.insert(
                                        node.getId(),
                                        node.getVector());
                            }

                            buildTime =
                                    (System.nanoTime() - start)
                                            / 1e6;

                            return index;
                        }

                        @Override
                        protected void done() {

                            try {

                                hnsw = get();
                                dataset = generated;

                                graphPanel.setGraph(
                                        hnsw.getNodes());

                                layerBox.removeAllItems();

                                for (int i = 0;
                                     i <= hnsw.getMaxLevel();
                                     i++) {

                                    layerBox.addItem(i);
                                }

                                output.setText(
                                        "Graf uspjesno izgradjen!\n");

                                output.append(
                                        "Broj cvorova: "
                                                + hnsw.size() + "\n");

                                output.append(
                                        "Vrijeme izgradnje: "
                                                + String.format(
                                                "%.3f ms", buildTime)
                                                + "\n");

                                for (int layer = hnsw.getMaxLevel();
                                     layer >= 0; layer--) {

                                    int count = 0;

                                    for (Node node :
                                            hnsw.getNodes()) {

                                        if (node.getLevel()
                                                >= layer) {
                                            count++;
                                        }
                                    }

                                    output.append(
                                            "Sloj " + layer
                                                    + ": " + count
                                                    + " cvorova\n");
                                }

                            } catch (Exception ex) {

                                output.setText(
                                        "Greska: " + ex.getMessage());

                            } finally {

                                buildButton.setEnabled(true);
                                searchButton.setEnabled(
                                        hnsw != null);
                                animationButton.setEnabled(hnsw != null);
                            }
                        }
                    };

            worker.execute();

        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void search() {

        if (hnsw == null) {
            return;
        }

        try {

            int k = Integer.parseInt(
                    kField.getText().trim());

            int ef = Integer.parseInt(
                    efSearchField.getText().trim());

            double x = Double.parseDouble(
                    xField.getText().trim());

            double y = Double.parseDouble(
                    yField.getText().trim());

            if (k < 1 || k > hnsw.size() ||
                    ef < k || ef > 2000 ||
                    !Double.isFinite(x) ||
                    !Double.isFinite(y) ||
                    x < 0 || x > 1 ||
                    y < 0 || y > 1) {

                throw new IllegalArgumentException(
                        "Provjerite k, efSearch "
                                + "i koordinate upita.");
            }

            double[] query = {x, y};

            hnsw.resetDistanceCalculations();

            long start = System.nanoTime();

            List<SearchResult> approximate =
                    hnsw.search(query, k, ef);

            double hnswTime =
                    (System.nanoTime() - start) / 1e6;

            start = System.nanoTime();

            List<SearchResult> exact =
                    BruteForce.search(dataset, query, k);

            double bruteTime =
                    (System.nanoTime() - start) / 1e6;

            double recall = Benchmark.recall(
                    exact, approximate);

            graphPanel.setResults(
                    query, approximate);

            layerBox.setSelectedItem(0);

            output.setText("REZULTATI PRETRAGE\n");

            output.append(String.format(
                    "HNSW: %.4f ms%n", hnswTime));

            output.append(String.format(
                    "Brute Force: %.4f ms%n", bruteTime));

            output.append(String.format(
                    "Recall@%d: %.2f%%%n",
                    k, recall * 100));

            output.append(
                    "HNSW broj udaljenosti: "
                            + hnsw.getDistanceCalculations()
                            + "\n");

            output.append(
                    "Brute Force broj udaljenosti: "
                            + dataset.size() + "\n\n");

            output.append("Najblizi susjedi:\n");

            for (SearchResult result : approximate) {

                output.append(String.format(
                        "ID: %d | Udaljenost: %.6f%n",
                        result.getNode().getId(),
                        result.getDistance()));
            }

        } catch (Exception ex) {
            showError(ex.getMessage());
        }
        output.setCaretPosition(0);
    }

    private void animateSearch() {

        if (hnsw == null) {
            return;
        }

        try {

            int k = Integer.parseInt(
                    kField.getText().trim());

            int ef = Integer.parseInt(
                    efSearchField.getText().trim());

            double x = Double.parseDouble(
                    xField.getText().trim());

            double y = Double.parseDouble(
                    yField.getText().trim());

            if (k < 1 || k > hnsw.size() ||
                    ef < k || ef > 2000 ||
                    !Double.isFinite(x) ||
                    !Double.isFinite(y) ||
                    x < 0 || x > 1 ||
                    y < 0 || y > 1) {

                throw new IllegalArgumentException(
                        "Neispravni parametri pretrage.");
            }

            double[] query = {x, y};

            hnsw.resetDistanceCalculations();

            List<SearchResult> results;

            hnsw.startTracing();

            try {
                results = hnsw.search(query, k, ef);
            } finally {
                hnsw.stopTracing();
            }

            List<SearchStep> steps =
                    hnsw.getSearchSteps();

            long calculations =
                    hnsw.getDistanceCalculations();

            List<SearchResult> exact =
                    BruteForce.search(dataset, query, k);

            double recall =
                    Benchmark.recall(exact, results);

            graphPanel.startAnimation(query);

            buildButton.setEnabled(false);
            searchButton.setEnabled(false);
            animationButton.setEnabled(false);
            randomButton.setEnabled(false);
            layerBox.setEnabled(false);

            output.setText(
                    "Animacija HNSW pretrage...\n");

            final int[] index = {0};

            Timer timer = new Timer(800, null);

            timer.addActionListener(e -> {

                if (index[0] < steps.size()) {

                    SearchStep step =
                            steps.get(index[0]);

                    layerBox.setSelectedItem(
                            step.layer());

                    graphPanel.showStep(step);

                    output.append(
                            "Korak " + (index[0] + 1)
                                    + " | Sloj: " + step.layer()
                                    + " | Cvor: "
                                    + step.node().getId()
                                    + "\n");

                    index[0]++;

                } else {

                    timer.stop();

                    layerBox.setSelectedItem(0);

                    graphPanel.finishAnimation(
                            query, results);

                    output.append(
                            "\nPretraga zavrsena!\n");

                    output.append(String.format(
                            "Recall@%d: %.2f%%%n",
                            k, recall * 100));

                    output.append(
                            "Broj racunanja udaljenosti: "
                                    + calculations + "\n");

                    output.append(
                            "\nNajblizi susjedi:\n");

                    for (SearchResult result : results) {

                        output.append(
                                result.toString() + "\n");
                    }

                    buildButton.setEnabled(true);
                    searchButton.setEnabled(true);
                    animationButton.setEnabled(true);
                    randomButton.setEnabled(true);
                    layerBox.setEnabled(true);
                }
            });

            timer.start();

        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private JLabel legendItem(String text, Color color) {

        JLabel label = new JLabel("● " + text);

        label.setForeground(color);

        label.setFont(new Font(
                "SansSerif", Font.BOLD, 13));

        return label;
    }

    private void showCharts() {

        JFrame frame = new JFrame(
                "HNSW - Analiza performansi");

        frame.setSize(950, 750);

        frame.setLocationRelativeTo(this);

        frame.setDefaultCloseOperation(
                JFrame.DISPOSE_ON_CLOSE);

        frame.setLayout(new BorderLayout());

        JPanel charts = new JPanel(
                new GridLayout(2, 1, 10, 10));

        charts.add(new PerformancePanel(false));

        charts.add(new PerformancePanel(true));

        JLabel description = new JLabel(
                "N = 10000 | d = 32 | M = 16 | "
                        + "efConstruction = 100 | k = 10",
                SwingConstants.CENTER);

        frame.add(description, BorderLayout.NORTH);
        frame.add(charts, BorderLayout.CENTER);

        frame.setVisible(true);
    }

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Greska",
                JOptionPane.ERROR_MESSAGE);
    }
}
