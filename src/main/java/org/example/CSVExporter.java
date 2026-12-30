package org.example;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Locale;

public class CSVExporter {

    private static final String FILE_NAME =
            "benchmark_results.csv";

    public static void save(
            int n,
            int dimension,
            int k,
            int M,
            int efConstruction,
            int efSearch,
            double buildTime,
            double bruteTime,
            double hnswTime,
            double recall,
            double calculations) {

        File file = new File(FILE_NAME);

        boolean writeHeader =
                !file.exists() || file.length() == 0;

        try (FileWriter writer =
                     new FileWriter(file, true)) {

            if (writeHeader) {

                writer.write(
                        "N,Dimension,K,M,"
                                + "efConstruction,efSearch,"
                                + "BuildTime_ms,BruteForce_ms,"
                                + "HNSW_ms,Speedup,Recall_percent,"
                                + "HNSW_QPS,DistanceCalculations\n");
            }

            writer.write(String.format(
                    Locale.US,
                    "%d,%d,%d,%d,%d,%d,"
                            + "%.4f,%.4f,%.4f,%.4f,"
                            + "%.4f,%.4f,%.4f%n",
                    n,
                    dimension,
                    k,
                    M,
                    efConstruction,
                    efSearch,
                    buildTime,
                    bruteTime,
                    hnswTime,
                    bruteTime / hnswTime,
                    recall * 100,
                    1000.0 / hnswTime,
                    calculations));

            System.out.println(
                    "Rezultati spremljeni u "
                            + FILE_NAME);

        } catch (IOException e) {

            System.err.println(
                    "Greska pri spremanju rezultata: "
                            + e.getMessage());
        }
    }
}
