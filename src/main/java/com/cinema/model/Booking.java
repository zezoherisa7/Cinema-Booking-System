package com.cinema.model;

import com.cinema.exception.BookingException;

public class Booking {
    private String bookingId;
    private Customer customer;
    private Show show;
    private Seat seat;
    private double totalPrice;

    public Booking(String bookingId, Customer customer, Show show, Seat seat) throws BookingException {
        if (seat.isReserved()) {
            throw new BookingException("Sorry, the seat " + seat.getSeatNumber() + " Already reserved for another user!");
        }

        double price = show.getTicketPrice();

        if (!customer.pay(price)) {
            throw new BookingException("Booking failed! Your current balance (" + customer.getWalletBalance() + " EGP) Not enough to buy the ticket at the price " + price + " EGP.");
        }

        this.bookingId = bookingId;
        this.customer = customer;
        this.show = show;
        this.seat = seat;
        this.totalPrice = price;

        seat.reserve();
        System.out.println("Booking successful! Booking code: " + bookingId + " | seat: " + seat.getSeatNumber());
    }
    public String getBookingId() { return bookingId; }
    public Customer getCustomer() { return customer; }
    public Show getShow() { return show; }
    public Seat getSeat() { return seat; }
    public double getTotalPrice() { return totalPrice; }
}