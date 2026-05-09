package com.cinema.model;

public class MovieShow extends Show {
    private String genre;
    private int durationMinutes;

    public MovieShow(String id, String title, String time, double basePrice, String genre, int durationMinutes) {
        super(id, title, time, basePrice);
        this.genre = genre;
        this.durationMinutes = durationMinutes;
    }

    @Override
    public String getShowDetails() {
        return "Movie: " + getTitle() + " | Genre: " + genre + " | Duration: " + durationMinutes + " mins | Time: " + getTime();
    }

    @Override
    public double getTicketPrice() {
        return this.basePrice;
    }
}