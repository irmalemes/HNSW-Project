package org.example;

import java.util.List;

public class Main {

    public static void main(String[] args) {

        System.out.println("HNSW PROJEKT");
        System.out.println("Testiranje algoritma\n");

        // Osnovni test ispravnosti
        HNSW hnsw = new HNSW(4, 50);

        hnsw.insert(1, new double[]{0, 0});
        hnsw.insert(2, new double[]{1, 1});
        hnsw.insert(3, new double[]{2, 2});
        hnsw.insert(4, new double[]{5, 5});
        hnsw.insert(5, new double[]{10, 10});

        double[] query = {1.1, 1.1};

        List<SearchResult> results =
                hnsw.search(query, 3, 20);

        System.out.println("Najblizi susjedi:");

        for (SearchResult result : results) {
            System.out.println(result);
        }

        hnsw.printGraphInfo();

        // Testiranje uticaja parametra efSearch

        System.out.println("\nEKSPERIMENT A - UTICAJ M");

        Benchmark.run(10000, 32, 10, 4, 100, 50);
        Benchmark.run(10000, 32, 10, 8, 100, 50);
        Benchmark.run(10000, 32, 10, 16, 100, 50);
        Benchmark.run(10000, 32, 10, 32, 100, 50);
        Benchmark.run(10000, 32, 10, 64, 100, 50);

        System.out.println("\nEKSPERIMENT B - UTICAJ efConstruction");

        Benchmark.run(10000, 32, 10, 16, 25, 50);
        Benchmark.run(10000, 32, 10, 16, 50, 50);
        Benchmark.run(10000, 32, 10, 16, 100, 50);
        Benchmark.run(10000, 32, 10, 16, 200, 50);
        Benchmark.run(10000, 32, 10, 16, 400, 50);
    }
}
