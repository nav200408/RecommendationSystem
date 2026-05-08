package com.example.demo.model;

public class MatchResult {
    private String buyer;
    private String seller;
    private double fitnessBtoS;
    private double fitnessStoB;

    // No-args constructor (Good practice for serialization libraries)
    public MatchResult() {
    }

    public MatchResult(String buyer, String seller, double f1, double f2) {
        this.buyer = buyer;
        this.seller = seller;
        this.fitnessBtoS = f1;
        this.fitnessStoB = f2;
    }

    // Getters are required for Spring to send this as JSON
    public String getBuyer() {
        return buyer;
    }

    public void setBuyer(String buyer) {
        this.buyer = buyer;
    }

    public String getSeller() {
        return seller;
    }

    public void setSeller(String seller) {
        this.seller = seller;
    }

    public double getFitnessBtoS() {
        return fitnessBtoS;
    }

    public void setFitnessBtoS(double fitnessBtoS) {
        this.fitnessBtoS = fitnessBtoS;
    }

    public double getFitnessStoB() {
        return fitnessStoB;
    }

    public void setFitnessStoB(double fitnessStoB) {
        this.fitnessStoB = fitnessStoB;
    }

    @Override
    public String toString() {
        return "MatchResult{" +
                "buyer='" + buyer + '\'' +
                ", seller='" + seller + '\'' +
                ", fitnessBtoS=" + fitnessBtoS +
                ", fitnessStoB=" + fitnessStoB +
                '}';
    }
}