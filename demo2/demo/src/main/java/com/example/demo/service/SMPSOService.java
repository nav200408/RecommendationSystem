package com.example.demo.service;

import com.example.demo.model.Buyer;
import com.example.demo.model.Particle;
import com.example.demo.model.Seller;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
@Service
public class SMPSOService {
    private FitnessService fitnessService = new FitnessService();
    private MutationService mutationService = new MutationService();
    private ParetoHelperService paretoHelperService = new ParetoHelperService();

    public List<Seller> Smpso(Buyer buyer, List<Seller> sellers) {
        int SWARM_SIZE = 50;
        int MAX_ITER = 5000;
        int ARCHIVE_SIZE = 50;
        int dimensions = 1; // chọn 1 seller
        Random rand = new Random();

        List<Seller> availableSellers = new ArrayList<>(sellers);
        List<Seller> bestSellers = new ArrayList<>();

        // Khởi tạo swarm
        List<Particle> swarm = new ArrayList<>();
        for (int i = 0; i < SWARM_SIZE; i++) {
            swarm.add(new Particle(dimensions));
        }

        List<Particle> archive = new ArrayList<>();

        for (int iter = 0; iter < MAX_ITER; iter++) {
            for (Particle p : swarm) {

                // Lấy seller từ danh sách gốc để tính fitness
                int idx = Math.min((int) Math.floor(p.position[0] * sellers.size()), sellers.size() - 1);
                Seller s = sellers.get(idx);

                // 2 objectives
                double obj1 = fitnessService.fitness(buyer, s);
                double obj2 = fitnessService.fitnessStoB(s, buyer);
                double[] current = new double[]{obj1, obj2};

                // Cập nhật best cá nhân
                if (ParetoHelperService.dominates(current, p.bestObjectives)) {
                    p.bestObjectives = current;
                    p.bestPosition = Arrays.copyOf(p.position, p.position.length);
                }

                // Cập nhật archive
                updateArchive(archive, p.clone(), ARCHIVE_SIZE);
            }

            // Cập nhật velocity + position
            for (Particle p : swarm) {
                if (archive.isEmpty()) continue;

                Particle leader = archive.get(rand.nextInt(archive.size()));

                for (int d = 0; d < dimensions; d++) {
                    double r1 = rand.nextDouble();
                    double r2 = rand.nextDouble();

                    p.velocity[d] = 0.4 * p.velocity[d] +
                            1.5 * r1 * (p.bestPosition[d] - p.position[d]) +
                            1.5 * r2 * (leader.bestPosition[d] - p.position[d]);

                    p.position[d] += p.velocity[d];
                    if (p.position[d] < 0) p.position[d] = 0;
                    if (p.position[d] > 1) p.position[d] = 1;
                }

                MutationService.mutate(p);
            }
        }

        // --- Trả về seller duy nhất ---
        Crowding.computeCrowding(archive, 2);
        archive.sort((a, b) -> Double.compare(b.crowding, a.crowding));

        for (Particle p : archive) {
            if (availableSellers.isEmpty()) break;

            // Chọn seller từ danh sách còn khả dụng
            int idx = Math.min((int) Math.floor(p.bestPosition[0] * availableSellers.size()), availableSellers.size() - 1);
            Seller s = availableSellers.get(idx);

            bestSellers.add(s);
            availableSellers.remove(s); // Loại seller đã chọn
        }

        return bestSellers;
    }

    private void updateArchive(List<Particle> archive, Particle newP, int maxSize) {

        // Remove dominated
        archive.removeIf(p -> ParetoHelperService.dominates(newP.bestObjectives, p.bestObjectives));

        // If archive dominates new → reject
        for (Particle p : archive) {
            if (ParetoHelperService.dominates(p.bestObjectives, newP.bestObjectives)) {
                return;
            }
        }

        // Add new particle
        archive.add(newP);

        // If too large → use crowding distance
        if (archive.size() > maxSize) {
            Crowding.computeCrowding(archive, 2);
            archive.sort((a, b) -> Double.compare(b.crowding, a.crowding));
            archive.remove(archive.size() - 1);
        }
    }

    public List<Buyer> Smpso(Seller seller, List<Buyer> buyers) {
        int SWARM_SIZE = 50;
        int MAX_ITER = 4000;
        int ARCHIVE_SIZE = 50;
        int dimensions = 1; // chọn 1 seller
        Random rand = new Random();

        List<Buyer> availableBuyers = new ArrayList<>(buyers);
        List<Buyer> bestBuyers = new ArrayList<>();

        // Khởi tạo swarm
        List<Particle> swarm = new ArrayList<>();
        for (int i = 0; i < SWARM_SIZE; i++) {
            swarm.add(new Particle(dimensions));
        }

        List<Particle> archive = new ArrayList<>();

        for (int iter = 0; iter < MAX_ITER; iter++) {
            for (Particle p : swarm) {

                // Lấy seller từ danh sách gốc để tính fitness
                int idx = Math.min((int) Math.floor(p.position[0] * buyers.size()), buyers.size() - 1);
                Buyer b = buyers.get(idx);

                // 2 objectives
                double obj1 = fitnessService.fitness(b, seller);
                double obj2 = fitnessService.fitnessStoB(seller, b);
                double[] current = new double[]{obj1, obj2};

                // Cập nhật best cá nhân
                if (ParetoHelperService.dominates(current, p.bestObjectives)) {
                    p.bestObjectives = current;
                    p.bestPosition = Arrays.copyOf(p.position, p.position.length);
                }

                // Cập nhật archive
                updateArchive(archive, p.clone(), ARCHIVE_SIZE);
            }

            // Cập nhật velocity + position
            for (Particle p : swarm) {
                if (archive.isEmpty()) continue;

                Particle leader = archive.get(rand.nextInt(archive.size()));

                for (int d = 0; d < dimensions; d++) {
                    double r1 = rand.nextDouble();
                    double r2 = rand.nextDouble();

                    p.velocity[d] = 0.4 * p.velocity[d] +
                            1.5 * r1 * (p.bestPosition[d] - p.position[d]) +
                            1.5 * r2 * (leader.bestPosition[d] - p.position[d]);

                    p.position[d] += p.velocity[d];
                    if (p.position[d] < 0) p.position[d] = 0;
                    if (p.position[d] > 1) p.position[d] = 1;
                }

                MutationService.mutate(p);
            }
        }

        // --- Trả về seller duy nhất ---
        Crowding.computeCrowding(archive, 2);
        archive.sort((a, b) -> Double.compare(b.crowding, a.crowding));

        for (Particle p : archive) {
            if (availableBuyers.isEmpty()) break;

            // Chọn seller từ danh sách còn khả dụng
            int idx = Math.min((int) Math.floor(p.bestPosition[0] * availableBuyers.size()), availableBuyers.size() - 1);
            Buyer s = availableBuyers.get(idx);

            bestBuyers.add(s);
            availableBuyers.remove(s); // Loại seller đã chọn
        }

        return bestBuyers;
    }
}
