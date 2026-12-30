package org.example;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Benchmark {

    public static double recall(
            List<SearchResult> exact,
            List<SearchResult> approximate) {

        if (exact.isEmpty()) {
            return 0.0;
        }

        Set<Integer> exactIds = new HashSet<>();

        for (SearchResult result : exact) {
            exactIds.add(result.getNode().getId());
        }

        int matches = 0;

        for (SearchResult result : approximate) {

            if (exactIds.remove(
                    result.getNode().getId())) {
                matches++;
            }
        }

        return (double) matches / exact.size();
    }

    public static void run(
            int n,
            int dimension,
            int k,
            int M,
            int efConstruction,
            int efSearch) {

        int queryCount = 100;

        List<Node> dataset =
                DatasetGenerator.generate(
                        n, dimension, 42);

        HNSW hnsw = new HNSW(M, efConstruction);

        long start = System.nanoTime();

        for (Node node : dataset) {
            hnsw.insert(
                    node.getId(), node.getVector());
        }

        double buildTime =
                (System.nanoTime() - start) / 1e6;

        // Zagrijavanje JVM-a prije mjerenja
        for (int i = 0; i < 30; i++) {

            double[] query =
                    DatasetGenerator.generateQuery(
                            dimension, 1000 + i);

            BruteForce.search(dataset, query, k);
            hnsw.search(query, k, efSearch);
        }

        long bruteTime = 0;
        long hnswTime = 0;
        double totalRecall = 0;

        hnsw.resetDistanceCalculations();

        for (int i = 0; i < queryCount; i++) {

            double[] query =
                    DatasetGenerator.generateQuery(
                            dimension, 2000 + i);

            start = System.nanoTime();

            List<SearchResult> exact =
                    BruteForce.search(dataset, query, k);

            bruteTime += System.nanoTime() - start;

            start = System.nanoTime();

            List<SearchResult> approximate =
                    hnsw.search(query, k, efSearch);

            hnswTime += System.nanoTime() - start;

            totalRecall += recall(exact, approximate);
        }

        double avgBrute =
                bruteTime / (1e6 * queryCount);

        double avgHnsw =
                hnswTime / (1e6 * queryCount);

        double avgRecall = totalRecall / queryCount;

        double avgCalculations =
                (double) hnsw.getDistanceCalculations()
                        / queryCount;

        System.out.println(
                "\n========== BENCHMARK ==========");

        System.out.println("N = " + n);
        System.out.println("Dimenzija = " + dimension);
        System.out.println("k = " + k);
        System.out.println("M = " + M);
        System.out.println(
                "efConstruction = " + efConstruction);
        System.out.println("efSearch = " + efSearch);

        System.out.printf(
                "Vrijeme izgradnje: %.3f ms%n",
                buildTime);

        System.out.printf(
                "Brute Force: %.4f ms/upit%n",
                avgBrute);

        System.out.printf(
                "HNSW: %.4f ms/upit%n",
                avgHnsw);

        System.out.printf(
                "Ubrzanje: %.2fx%n",
                avgBrute / avgHnsw);

        System.out.printf(
                "Recall@%d: %.2f%%%n",
                k, avgRecall * 100);

        System.out.printf(
                "HNSW QPS: %.2f%n",
                queryCount * 1e9 / hnswTime);

        System.out.println(
                "Brute Force broj udaljenosti: " + n);

        System.out.printf(
                "HNSW prosjecan broj udaljenosti: %.2f%n",
                avgCalculations);

        System.out.println(
                "===============================");

        hnsw.printGraphInfo();

        CSVExporter.save(
                n,
                dimension,
                k,
                M,
                efConstruction,
                efSearch,
                buildTime,
                avgBrute,
                avgHnsw,
                avgRecall,
                avgCalculations);
    }
}
