package org.example;

import java.util.*;

public class HNSW {

    private final int M;
    private final int efConstruction;
    private final double mL;

    private final Random random = new Random(42);
    private final List<Node> nodes = new ArrayList<>();

    private Node entryPoint;
    private int maxLevel = -1;
    private int dimension = -1;

    private long distanceCalculations = 0;

    private boolean tracing = false;

    private final List<SearchStep> searchSteps =
            new ArrayList<>();

    public void startTracing() {
        searchSteps.clear();
        tracing = true;
    }

    public void stopTracing() {
        tracing = false;
    }

    public List<SearchStep> getSearchSteps() {
        return new ArrayList<>(searchSteps);
    }

    public HNSW(int M, int efConstruction) {

        if (M < 2 || efConstruction < M) {
            throw new IllegalArgumentException(
                    "Neispravni HNSW parametri.");
        }

        this.M = M;
        this.efConstruction = efConstruction;
        this.mL = 1.0 / Math.log(M);
    }

    // Nasumicna dodjela nivoa
    private int randomLevel() {

        double u = 1.0 - random.nextDouble();

        return (int) Math.floor(
                -Math.log(u) * mL);
    }

    // Racunanje udaljenosti uz brojanje operacija
    private double distance(double[] query, Node node) {
        distanceCalculations++;

        return node.distanceTo(query);
    }

    // Pretraga jednog sloja grafa
    private List<SearchResult> searchLayer(
            double[] query,
            Node entry,
            int ef,
            int layer) {

        Set<Node> visited = new HashSet<>();

        // Min-heap: najblizi kandidat na vrhu
        PriorityQueue<SearchResult> candidates =
                new PriorityQueue<>(
                        Comparator.comparingDouble(
                                SearchResult::getDistance));

        // Max-heap: najudaljeniji rezultat na vrhu
        PriorityQueue<SearchResult> results =
                new PriorityQueue<>(
                        Comparator.comparingDouble(
                                        SearchResult::getDistance)
                                .reversed());

        SearchResult initial = new SearchResult(
                entry, distance(query, entry));

        candidates.add(initial);
        results.add(initial);
        visited.add(entry);

        while (!candidates.isEmpty()) {

            SearchResult current = candidates.poll();

            if (results.size() >= ef &&
                    current.getDistance() >
                            results.peek().getDistance()) {
                break;
            }

            if (tracing) {
                searchSteps.add(
                        new SearchStep(
                                current.getNode(), layer));
            }

            for (Node neighbor :
                    current.getNode().getNeighbors(layer)) {

                if (!visited.add(neighbor)) {
                    continue;
                }

                double dist = distance(query, neighbor);

                if (results.size() < ef ||
                        dist < results.peek().getDistance()) {

                    SearchResult result =
                            new SearchResult(neighbor, dist);

                    candidates.add(result);
                    results.add(result);

                    if (results.size() > ef) {
                        results.poll();
                    }
                }
            }
        }

        List<SearchResult> sorted =
                new ArrayList<>(results);

        sorted.sort(Comparator.comparingDouble(
                SearchResult::getDistance));

        return sorted;
    }

    private List<Node> selectNeighbors(
            List<SearchResult> candidates, int limit) {

        List<SearchResult> sorted =
                new ArrayList<>(candidates);

        sorted.sort(Comparator.comparingDouble(
                SearchResult::getDistance));

        List<Node> selected = new ArrayList<>();

        for (SearchResult candidate : sorted) {

            if (selected.size() >= limit) {
                break;
            }

            Node candidateNode = candidate.getNode();

            boolean goodCandidate = true;

            double[] candidateVector =
                    candidateNode.getVector();

            for (Node neighbor : selected) {

                double dist = distance(
                        candidateVector, neighbor);

                if (dist < candidate.getDistance()) {
                    goodCandidate = false;
                    break;
                }
            }

            if (goodCandidate) {
                selected.add(candidateNode);
            }
        }

        return selected;
    }


    // Ogranicavanje broja susjeda
    private void pruneNeighbors(Node node, int layer) {

        int limit = (layer == 0) ? 2 * M : M;

        List<Node> neighbors = node.getNeighbors(layer);

        if (neighbors.size() <= limit) {
            return;
        }

        double[] vector = node.getVector();

        List<SearchResult> candidates =
                new ArrayList<>();

        for (Node neighbor : neighbors) {

            candidates.add(new SearchResult(
                    neighbor,
                    distance(vector, neighbor)));
        }

        List<Node> selected =
                selectNeighbors(candidates, limit);

        neighbors.clear();
        neighbors.addAll(selected);
    }


    // Umetanje novog vektora
    public void insert(int id, double[] vector) {

        if (vector.length == 0) {
            throw new IllegalArgumentException(
                    "Vektor ne smije biti prazan.");
        }

        if (dimension == -1) {
            dimension = vector.length;
        }

        if (vector.length != dimension) {
            throw new IllegalArgumentException(
                    "Neispravna dimenzija vektora.");
        }

        int level = randomLevel();

        Node newNode = new Node(id, vector, level);

        if (entryPoint == null) {

            entryPoint = newNode;
            maxLevel = level;
            nodes.add(newNode);

            return;
        }

        Node current = entryPoint;

        // Pohlepna pretraga visih slojeva
        for (int layer = maxLevel;
             layer > level; layer--) {

            current = searchLayer(
                    vector, current, 1, layer)
                    .get(0).getNode();
        }

        // Povezivanje na odgovarajucim slojevima
        for (int layer = Math.min(level, maxLevel);
             layer >= 0; layer--) {

            List<SearchResult> candidates =
                    searchLayer(vector, current,
                            efConstruction, layer);

            List<Node> selected =
                    selectNeighbors(candidates, M);

            for (Node neighbor : selected) {

                newNode.addNeighbor(neighbor, layer);
                neighbor.addNeighbor(newNode, layer);

                pruneNeighbors(neighbor, layer);
            }

            if (!candidates.isEmpty()) {
                current = candidates.get(0).getNode();
            }
        }

        nodes.add(newNode);

        if (level > maxLevel) {
            entryPoint = newNode;
            maxLevel = level;
        }
    }

    // Pretraga k najblizih susjeda
    public List<SearchResult> search(
            double[] query, int k, int efSearch) {

        if (k <= 0 || efSearch <= 0) {
            throw new IllegalArgumentException(
                    "k i efSearch moraju biti pozitivni.");
        }

        if (entryPoint == null) {
            return new ArrayList<>();
        }

        if (query.length != dimension) {
            throw new IllegalArgumentException(
                    "Neispravna dimenzija upita.");
        }

        Node current = entryPoint;

        // Pretraga od najviseg sloja do sloja 1
        for (int layer = maxLevel;
             layer > 0; layer--) {

            current = searchLayer(
                    query, current, 1, layer)
                    .get(0).getNode();
        }

        // Detaljna pretraga na sloju 0
        List<SearchResult> results =
                searchLayer(query, current,
                        Math.max(k, efSearch), 0);

        return new ArrayList<>(
                results.subList(
                        0, Math.min(k, results.size())));
    }

    public int size() {
        return nodes.size();
    }

    public int getMaxLevel() {
        return maxLevel;
    }

    public long getDistanceCalculations() {
        return distanceCalculations;
    }

    public void resetDistanceCalculations() {
        distanceCalculations = 0;
    }

    public List<Node> getNodes() {
        return Collections.unmodifiableList(nodes);
    }

    // Ispis broja cvorova po slojevima
    public void printGraphInfo() {

        System.out.println("Broj cvorova: " + size());
        System.out.println("Najvisi sloj: " + maxLevel);

        for (int layer = maxLevel;
             layer >= 0; layer--) {

            int count = 0;

            for (Node node : nodes) {
                if (node.getLevel() >= layer) {
                    count++;
                }
            }

            System.out.println(
                    "Sloj " + layer + ": "
                            + count + " cvorova");
        }
    }
}
