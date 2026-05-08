package com.example.demo.model;
import java.util.List;

public class ParticipantSeller {
    public Seller seller; // Changed from String name to Seller object
    public List<Buyer> preferences;

    public ParticipantSeller(Seller seller, List<Buyer> preferences) {
        this.seller = seller;
        this.preferences = preferences;
    }
}