package com.example.demo.service;

import com.example.demo.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class GaleShapleyService {

    @Autowired
    private FitnessService fitnessService;

    public List<MatchResult> stableMatchingWithFitness(
            List<ParticipantBuyer> buyers,
            List<ParticipantSeller> sellers
    ) {
        System.out.println("--- Starting Gale-Shapley ---");
        System.out.println("Buyers Count: " + buyers.size());
        System.out.println("Sellers Count: " + sellers.size());

        // 1. Map Names to Objects
        Map<String, ParticipantBuyer> buyerMap = new HashMap<>();
        Map<String, Buyer> rawBuyerObjectMap = new HashMap<>();
        for (ParticipantBuyer b : buyers) {
            // Trim names to avoid whitespace issues "Buyer 1 " vs "Buyer 1"
            String cleanName = b.buyer.getName().trim();
            buyerMap.put(cleanName, b);
            rawBuyerObjectMap.put(cleanName, b.buyer);
        }

        Map<String, ParticipantSeller> sellerMap = new HashMap<>();
        Map<String, Seller> rawSellerObjectMap = new HashMap<>();
        for (ParticipantSeller s : sellers) {
            String cleanName = s.seller.getName().trim();
            sellerMap.put(cleanName, s);
            rawSellerObjectMap.put(cleanName, s.seller);
        }

        // 2. Build Rank Map (Lower Integer = Higher Preference)
        Map<String, Map<String, Integer>> sellerRankMap = new HashMap<>();
        for (ParticipantSeller s : sellers) {
            Map<String, Integer> rank = new HashMap<>();
            List<Buyer> prefList = s.preferences;
            for (int i = 0; i < prefList.size(); i++) {
                rank.put(prefList.get(i).getName().trim(), i);
            }
            sellerRankMap.put(s.seller.getName().trim(), rank);
        }

        // 3. Initialize State
        Map<String, Integer> nextProposalIndex = new HashMap<>();
        Queue<String> freeBuyers = new LinkedList<>();

        for (ParticipantBuyer b : buyers) {
            String bName = b.buyer.getName().trim();
            nextProposalIndex.put(bName, 0);
            freeBuyers.add(bName);
        }

        Map<String, String> sellerPartner = new HashMap<>();
        Map<String, String> buyerPartner = new HashMap<>();

        // --- 4. Matching Algorithm ---
        while (!freeBuyers.isEmpty()) {
            String currentBuyerName = freeBuyers.poll();
            ParticipantBuyer buyerParticipant = buyerMap.get(currentBuyerName);

            int proposalIdx = nextProposalIndex.get(currentBuyerName);

            // Check if buyer has exhausted all preferences
            if (proposalIdx >= buyerParticipant.preferences.size()) {
                System.out.println("Buyer " + currentBuyerName + " has no more preferences left.");
                continue;
            }

            Seller targetSeller = buyerParticipant.preferences.get(proposalIdx);
            String targetSellerName = targetSeller.getName().trim();

            // Increment index
            nextProposalIndex.put(currentBuyerName, proposalIdx + 1);

            System.out.println(currentBuyerName + " proposes to " + targetSellerName);

            // --- CRITICAL FIX: Handling Unlisted Buyers ---
            // Determine the rank of this buyer for this seller.
            // If the seller didn't list this buyer, we give them a generic "Low Priority" rank (Size of list + 1)
            // instead of rejecting them immediately.
            int newBuyerRank;
            if (sellerRankMap.containsKey(targetSellerName) &&
                    sellerRankMap.get(targetSellerName).containsKey(currentBuyerName)) {
                newBuyerRank = sellerRankMap.get(targetSellerName).get(currentBuyerName);
            } else {
                // Seller didn't list this buyer. Treat as low priority but ACCEPTABLE.
                System.out.println("  -> (Note: " + targetSellerName + " did not originally list " + currentBuyerName + ". Using backup rank.)");
                newBuyerRank = Integer.MAX_VALUE;
            }

            String currentPartnerOfSeller = sellerPartner.get(targetSellerName);

            if (currentPartnerOfSeller == null) {
                // Seller is free -> Accept
                sellerPartner.put(targetSellerName, currentBuyerName);
                buyerPartner.put(currentBuyerName, targetSellerName);
                System.out.println("  -> Accepted (Free)");
            } else {
                // Seller is engaged -> Compare Ranks
                int currentPartnerRank;

                if (sellerRankMap.containsKey(targetSellerName) &&
                        sellerRankMap.get(targetSellerName).containsKey(currentPartnerOfSeller)) {
                    currentPartnerRank = sellerRankMap.get(targetSellerName).get(currentPartnerOfSeller);
                } else {
                    currentPartnerRank = Integer.MAX_VALUE;
                }

                if (newBuyerRank < currentPartnerRank) {
                    // New buyer is better
                    sellerPartner.put(targetSellerName, currentBuyerName);
                    buyerPartner.put(currentBuyerName, targetSellerName);
                    freeBuyers.add(currentPartnerOfSeller); // Old partner becomes free
                    System.out.println("  -> Accepted (Better than " + currentPartnerOfSeller + ")");
                } else {
                    // Current partner is better
                    freeBuyers.add(currentBuyerName);
                    System.out.println("  -> Rejected (Worse than " + currentPartnerOfSeller + ")");
                }
            }
        }

        // 5. Generate Results
        List<MatchResult> results = new ArrayList<>();
        for (Map.Entry<String, String> entry : buyerPartner.entrySet()) {
            String bName = entry.getKey();
            String sName = entry.getValue();

            Buyer bObj = rawBuyerObjectMap.get(bName);
            Seller sObj = rawSellerObjectMap.get(sName);

            if (bObj != null && sObj != null) {
                double f1 = fitnessService.fitness(bObj, sObj);
                double f2 = fitnessService.fitnessStoB(sObj, bObj);
                results.add(new MatchResult(bName, sName, f1, f2));
            }
        }

        System.out.println("--- Finished. Total Matches: " + results.size() + " ---");
        return results;
    }
}