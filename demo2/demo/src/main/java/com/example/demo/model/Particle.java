package com.example.demo.model;

import java.util.Arrays;
import java.util.Random;

public class Particle {
    public double[] position;
    public double[] velocity;
    public double[] bestPosition;
    public double[] bestObjectives;

    // Thêm biến crowding
    public double crowding;

    public Particle(int dimensions) {
        position = new double[dimensions];
        velocity = new double[dimensions];
        bestPosition = new double[dimensions];
        bestObjectives = new double[]{Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY};
        crowding = 0; // khởi tạo

        Random rand = new Random();
        for (int i = 0; i < dimensions; i++) {
            position[i] = rand.nextDouble();
            velocity[i] = rand.nextDouble() * 0.1;
            bestPosition[i] = position[i];
        }
    }

    public Particle clone() {
        Particle p = new Particle(position.length);
        p.position = Arrays.copyOf(position, position.length);
        p.velocity = Arrays.copyOf(velocity, velocity.length);
        p.bestPosition = Arrays.copyOf(bestPosition, bestPosition.length);
        p.bestObjectives = Arrays.copyOf(bestObjectives, bestObjectives.length);
        p.crowding = crowding; // copy giá trị crowding
        return p;
    }
}
