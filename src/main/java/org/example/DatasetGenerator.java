package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DatasetGenerator {

    public static List<Node> generate(
            int count, int dimension, long seed) {

        Random random = new Random(seed);
        List<Node> nodes = new ArrayList<>();

        for (int i = 0; i < count; i++) {

            double[] vector = new double[dimension];

            for (int j = 0; j < dimension; j++) {
                vector[j] = random.nextDouble();
            }

            nodes.add(new Node(i, vector, 0));
        }

        return nodes;
    }

    public static double[] generateQuery(
            int dimension, long seed) {

        Random random = new Random(seed);
        double[] query = new double[dimension];

        for (int i = 0; i < dimension; i++) {
            query[i] = random.nextDouble();
        }

        return query;
    }
}
