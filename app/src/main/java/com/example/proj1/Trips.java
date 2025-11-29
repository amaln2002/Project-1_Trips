package com.example.proj1;

public class Trips {
    private String destination;
    private String startDate;
    private String endDate;
    private String tripType;
    private String transportation;
    private double price;
    private String description;

    public Trips() {
    }

    public Trips(String transportation, String destination, String startDate,
                 String endDate, String tripType, double price, String description) {
        this.transportation = transportation;
        this.destination = destination;
        this.startDate = startDate;
        this.endDate = endDate;
        this.tripType = tripType;
        this.price = price;
        this.description = description;
    }

    // All getters and setters
    public String getTransportation() {
        return transportation;
    }

    public void setTransportation(String transportation) {
        this.transportation = transportation;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public String getTripType() {
        return tripType;
    }

    public void setTripType(String tripType) {
        this.tripType = tripType;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "Trips{" +
                "transportation='" + transportation + '\'' +
                ", destination='" + destination + '\'' +
                ", startDate='" + startDate + '\'' +
                ", endDate='" + endDate + '\'' +
                ", tripType='" + tripType + '\'' +
                ", price=" + price +
                ", description='" + description + '\'' +
                '}';
    }
}