package com.juspay.concurrency.buffer;

import com.juspay.concurrency.model.Transaction;
import java.util.LinkedList;
import java.util.Queue;

/**
 * A thread-safe bounded buffer using internal locks and wait/notify
 * coordination.
 * This simulates a message queue for transaction processing.
 */
public class BoundedBuffer {
    private final Queue<Transaction> buffer;
    private final int capacity;

    public BoundedBuffer(int capacity) {
        this.buffer = new LinkedList<>();
        this.capacity = capacity;
    }

    /**
     * Adds a transaction to the buffer. Blocks if the buffer is full.
     */
    public synchronized void put(Transaction transaction) throws InterruptedException {
        com.juspay.concurrency.monitor.Monitor.getInstance().addLog("[PRODUCER] Checking buffer...");
        while (buffer.size() == capacity) {
            System.out.println("[PRODUCER] Buffer Full. Waiting...");
            com.juspay.concurrency.monitor.Monitor.getInstance().addLog("[PRODUCER] Buffer Full. Waiting...");
            wait();
        }

        buffer.add(transaction);
        com.juspay.concurrency.monitor.Monitor.getInstance().updateBuffer(buffer.size(), capacity);
        com.juspay.concurrency.monitor.Monitor.getInstance().incrementProduced();
        System.out.println("[PRODUCER] Added Transaction: " + transaction.getId() + " | Buffer Size: " + buffer.size());

        // Notify all waiting consumers that data is available
        notifyAll();
    }

    /**
     * Retrieves and removes a transaction from the buffer. Blocks if the buffer is
     * empty.
     */
    public synchronized Transaction take() throws InterruptedException {
        com.juspay.concurrency.monitor.Monitor.getInstance().addLog("[CONSUMER] Checking buffer...");
        while (buffer.isEmpty()) {
            System.out.println("[CONSUMER] Buffer Empty. Waiting...");
            com.juspay.concurrency.monitor.Monitor.getInstance().addLog("[CONSUMER] Buffer Empty. Waiting...");
            wait();
        }

        Transaction transaction = buffer.poll();
        com.juspay.concurrency.monitor.Monitor.getInstance().updateBuffer(buffer.size(), capacity);
        com.juspay.concurrency.monitor.Monitor.getInstance().incrementConsumed();
        System.out
                .println("[CONSUMER] Removed Transaction: " + transaction.getId() + " | Buffer Size: " + buffer.size());

        // Notify all waiting producers that space is available
        notifyAll();
        return transaction;
    }

    public synchronized int size() {
        return buffer.size();
    }

    public int getCapacity() {
        return capacity;
    }
}
