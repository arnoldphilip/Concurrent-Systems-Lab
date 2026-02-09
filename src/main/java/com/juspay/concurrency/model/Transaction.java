package com.juspay.concurrency.model;

import java.util.UUID;

/**
 * Represents a payment transaction in the system.
 */
public class Transaction {
    private final String id;
    private final double amount;
    private final long timestamp;
    private String status;

    public Transaction(double amount) {
        this.id = UUID.randomUUID().toString();
        this.amount = amount;
        this.timestamp = System.currentTimeMillis();
        this.status = "CREATED";
    }

    public String getId() {
        return id;
    }

    public double getAmount() {
        return amount;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "id='" + id + '\'' +
                ", amount=" + amount +
                ", status='" + status + '\'' +
                '}';
    }
}
