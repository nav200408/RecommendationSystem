package com.example.demo.model;
import java.util.List;

public class ParticipantBuyer {
    public Buyer buyer; // Changed from String name to Buyer object
    public List<Seller> preferences;

    public ParticipantBuyer(Buyer buyer, List<Seller> preferences) {
        this.buyer = buyer;
        this.preferences = preferences;
    }
}