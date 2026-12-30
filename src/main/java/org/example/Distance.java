package org.example;

public class Distance {

    public static double euclidean(double[] a, double[] b) {

        if (a.length != b.length) {
            throw new IllegalArgumentException(
                    "Vektori moraju imati iste dimenzije.");
        }

        double sum = 0.0;

        for (int i = 0; i < a.length; i++) {
            double diff = a[i] - b[i];
            sum += diff * diff;
        }

        return Math.sqrt(sum);
    }
}
