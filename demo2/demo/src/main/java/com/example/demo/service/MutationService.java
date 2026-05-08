package com.example.demo.service;

import com.example.demo.model.Particle;

import java.util.Random;

public class MutationService {
    static double ETA = 40;

    public static void mutate(Particle p) {
        Random rand = new Random();
        for (int i = 0; i < p.position.length; i++) {
            if (rand.nextDouble() < 0.1) { // 10% mutation
                double u = rand.nextDouble();
                double delta;

                if (u < 0.5) {
                    delta = Math.pow(2*u, 1.0/(ETA+1)) - 1;
                } else {
                    delta = 1 - Math.pow(2*(1-u), 1.0/(ETA+1));
                }

                p.position[i] = p.position[i] + delta;
                if (p.position[i] < 0) p.position[i] = 0;
                if (p.position[i] > 1) p.position[i] = 1;
            }
        }
    }
}
