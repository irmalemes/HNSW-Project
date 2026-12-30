package org.example;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public class BruteForce {

    public static List<SearchResult> search(
            List<Node> nodes, double[] query, int k) {

        if (k <= 0) {
            throw new IllegalArgumentException(
                    "k mora biti pozitivan.");
        }

        // Max-heap: najudaljeniji rezultat je na vrhu
        PriorityQueue<SearchResult> results =
                new PriorityQueue<>(
                        Comparator.comparingDouble(
                                        SearchResult::getDistance)
                                .reversed());

        for (Node node : nodes) {

            double distance = node.distanceTo(query);

            results.add(new SearchResult(node, distance));

            if (results.size() > k) {
                results.poll();
            }
        }

        List<SearchResult> sorted =
                new ArrayList<>(results);

        sorted.sort(Comparator.comparingDouble(
                SearchResult::getDistance));

        return sorted;
    }
}
