package com.example.demo.model;

import java.util.List;

public class Seller {
    private String name; // tên seller (tùy chọn)

    // Text description
    private String locationDescription;
    private String facilitiesDescription;
    private String styleDescription;

    // Text embeddings
    private double[] locationEmbedding;
    private double[] facilitiesEmbedding;
    private double[] styleEmbedding;

    // Numeric features
    private double price;
    private double maintenanceCost;
    private double purchasingTime;
    private double numberOfBedrooms;
    private double area;
    private double numberOfFloors;

    private List<Double> weights;

    public Seller() {
    }

    public List<Double> getWeights() {
        return weights;
    }

    public void setWeights(List<Double> weights) {
        this.weights = weights;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocationDescription() {
        return locationDescription;
    }

    public void setLocationDescription(String locationDescription) {
        this.locationDescription = locationDescription;
    }

    public String getFacilitiesDescription() {
        return facilitiesDescription;
    }

    public void setFacilitiesDescription(String facilitiesDescription) {
        this.facilitiesDescription = facilitiesDescription;
    }

    public String getStyleDescription() {
        return styleDescription;
    }

    public void setStyleDescription(String styleDescription) {
        this.styleDescription = styleDescription;
    }

    public double[] getLocationEmbedding() {
        return locationEmbedding;
    }

    public void setLocationEmbedding(double[] locationEmbedding) {
        this.locationEmbedding = locationEmbedding;
    }

    public double[] getFacilitiesEmbedding() {
        return facilitiesEmbedding;
    }

    public void setFacilitiesEmbedding(double[] facilitiesEmbedding) {
        this.facilitiesEmbedding = facilitiesEmbedding;
    }

    public double[] getStyleEmbedding() {
        return styleEmbedding;
    }

    public void setStyleEmbedding(double[] styleEmbedding) {
        this.styleEmbedding = styleEmbedding;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public double getMaintenanceCost() {
        return maintenanceCost;
    }

    public void setMaintenanceCost(double maintenanceCost) {
        this.maintenanceCost = maintenanceCost;
    }

    public double getPurchasingTime() {
        return purchasingTime;
    }

    public void setPurchasingTime(double purchasingTime) {
        this.purchasingTime = purchasingTime;
    }

    public double getNumberOfBedrooms() {
        return numberOfBedrooms;
    }

    public void setNumberOfBedrooms(double numberOfBedrooms) {
        this.numberOfBedrooms = numberOfBedrooms;
    }

    public double getArea() {
        return area;
    }

    public void setArea(double area) {
        this.area = area;
    }

    public double getNumberOfFloors() {
        return numberOfFloors;
    }

    public void setNumberOfFloors(double numberOfFloors) {
        this.numberOfFloors = numberOfFloors;
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Seller)) return false;
        Seller s = (Seller) o;
        return this.name != null && this.name.equals(s.name);
    }

    @Override
    public int hashCode() {
        return name != null ? name.hashCode() : 0;
    }
}
