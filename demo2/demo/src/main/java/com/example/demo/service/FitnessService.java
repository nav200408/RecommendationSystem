package com.example.demo.service;

import com.example.demo.model.Buyer;
import com.example.demo.model.Seller;
import com.example.demo.utils.SimilarityUtil;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Service
public class FitnessService {

    // Total number of weighted factors (3 Embeddings + 4 Numerics)
    private static final int TOTAL_FACTORS = 7;
    private static final double FACTOR_WEIGHT = 1.0 / TOTAL_FACTORS; // Weight for each factor (approx 0.142857)

    public double fitness(Buyer buyer, Seller seller) {
        // --- 1. Embedding similarity: chuẩn hóa về [0,1] ---
        double locSim = (SimilarityUtil.cosineSimilarity(buyer.getLocationEmbedding(), seller.getLocationEmbedding()) + 1) /2*buyer.getWeights().get(1);
        double facSim = (SimilarityUtil.cosineSimilarity(buyer.getFacilitiesEmbedding(), seller.getFacilitiesEmbedding()) + 1) /2*buyer.getWeights().get(2);
        double styleSim = (SimilarityUtil.cosineSimilarity(buyer.getStyleEmbedding(), seller.getStyleEmbedding()) + 1)/2* buyer.getWeights().get(3);

        double roomSim =1/ (1+Math.abs(buyer.getNumberOfBedrooms() - seller.getNumberOfBedrooms()))*buyer.getWeights().get(0);
        double areaSim = 1.0 / (1 + Math.abs(buyer.getArea() - seller.getArea()))*buyer.getWeights().get(4);

        double totalScore = (locSim + facSim + styleSim + roomSim + areaSim) / 5.0+2;

        return totalScore;
    }

    public double fitnessStoB(Seller seller,Buyer buyer){
        double priceSim = 1.0 / (1 + Math.abs(buyer.getPrice() - seller.getPrice()) / 1_000_000)*seller.getWeights().get(0);
        double maintenanceSim = 1.0 / (1 + Math.abs(buyer.getMaintenanceCost() - seller.getMaintenanceCost()) / 100_000)*seller.getWeights().get(1);
        double purchasingTimeSim = 1.0 / (1 + Math.abs(buyer.getPurchasingTime() - seller.getPurchasingTime()) / 12.0)*seller.getWeights().get(2);

        double totalScoreStoB = (priceSim + maintenanceSim + purchasingTimeSim) / 3.0;
        return totalScoreStoB;
    }
}