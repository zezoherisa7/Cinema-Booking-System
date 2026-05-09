package com.cinema.model;

public abstract class Show implements Showable {
    private String id;
    private String title;
    private String time;
    protected double basePrice;

    public Show(String id, String title, String time, double basePrice) {
        this.id = id;
        this.title = title;
        this.time = time;
        this.basePrice = basePrice;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getTime() { return time; }

    public void setTime(String time) {
        this.time = time;
    }

    public void setBasePrice(double basePrice) {
        this.basePrice = basePrice;
    }
}