package com.cinema.model;

public class Customer extends User {
    private String membershipType;
    private double walletBalance;

    public Customer(String username, String email, String membershipType, double initialBalance) {
        super(username, email);
        this.membershipType = membershipType;
        this.walletBalance = initialBalance;
    }

    public void addFunds(double amount) {
        if (amount > 0) {
            this.walletBalance += amount;
            System.out.println("Successfully added " + amount + " EGP to your wallet.");
        }
    }

    public boolean pay(double amount) {
        if (this.walletBalance >= amount) {
            this.walletBalance -= amount;
            return true;
        }
        return false;
    }

    public String getMembershipType() { return membershipType; }
    public double getWalletBalance() { return walletBalance; }

    @Override
    public String getRole() {
        return "CUSTOMER";
    }
}