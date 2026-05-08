package com.example.demo.service;

import com.example.demo.model.Particle;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class Crowding {
    public static void computeCrowding(List<Particle> archive, int numObjectives) {
        int size = archive.size();
        if (size == 0) return;

        double[] distance = new double[size];
        Arrays.fill(distance, 0);

        for (int m = 0; m < numObjectives; m++) {

            int finalM = m;
            archive.sort(Comparator.comparingDouble(p -> p.bestObjectives[finalM]));

            distance[0] = distance[size - 1] = Double.POSITIVE_INFINITY;

            double min = archive.get(0).bestObjectives[m];
            double max = archive.get(size - 1).bestObjectives[m];
            if (max == min) continue;

            for (int i = 1; i < size - 1; i++) {
                double prev = archive.get(i - 1).bestObjectives[m];
                double next = archive.get(i + 1).bestObjectives[m];
                distance[i] += (next - prev) / (max - min);
            }
        }

        for (int i = 0; i < archive.size(); i++) {
            archive.get(i).crowding = distance[i];
        }
    }
}
