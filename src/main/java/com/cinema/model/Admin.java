package com.cinema.model;

import java.util.ArrayList;

public class Admin extends User {
    private String adminRole;
    public Admin(String username, String email, String adminRole) {
        super(username, email);
        this.adminRole = adminRole;
    }

    public void addNewShow(ArrayList<Show> showList, Show newShow) {
        if (newShow != null) {
            showList.add(newShow);
            System.out.println(" [admin " + getUsername() + "]: A new offer has been successfully added -> " + newShow.getTitle());
        }
    }

    public boolean cancelShow(ArrayList<Show> showList, Show show) {
        if (showList.contains(show)) {
            showList.remove(show);
            System.out.println(" [admin " + getUsername() + "]:The offer has been cancelled and deleted -> " + show.getTitle());
            return true;
        }
        System.out.println("Error: The offer does not exist at all!");
        return false;
    }

    public void updateShowPrice(Show show, double newPrice) {
        if (newPrice >= 0) {
            double oldPrice = show.getTicketPrice();
            show.setBasePrice(newPrice);
            System.out.println(" [admin " + getUsername() + "]: Ticket price has been changed [" + show.getTitle() +
                    "] from " + oldPrice + " EGP to " + newPrice + " EGP.");
        } else {
            System.out.println("Error: The ticket price cannot be negative!");
        }
    }

    public void updateShowTime(Show show, String newTime) {
        if (newTime != null && !newTime.trim().isEmpty()) {
            String oldTime = show.getTime();
            show.setTime(newTime);
            System.out.println(" [admin " + getUsername() + "]: Convert to Basic Latin [" + show.getTitle() +
                    "] from (" + oldTime + ") to (" + newTime + ").");
        } else {
            System.out.println(" Error: The new appointment is invalid!");
        }
    }

    public String getAdminRole() { return adminRole; }

    @Override
    public String getRole() {
        return "ADMIN";
    }
}