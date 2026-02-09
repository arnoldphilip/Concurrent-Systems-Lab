package com.lab.concurrency.producer;

import com.lab.concurrency.buffer.BoundedBuffer;
import com.lab.concurrency.model.Transaction;
import java.util.Random;

/**
 * Simulates a producer that generates payment transactions.
 */
public class TransactionProducer implements Runnable {
    private final BoundedBuffer buffer;
    private final int producerId;
    private final Random random = new Random();

    public TransactionProducer(BoundedBuffer buffer, int producerId) {
        this.buffer = buffer;
        this.producerId = producerId;
    }

    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                com.lab.concurrency.monitor.Monitor.getInstance().updateProducer(producerId, "IDLE");
                double amount = 10 + (1000 * random.nextDouble());
                Transaction transaction = new Transaction(amount);

                System.out.println("[Producer-" + producerId + "] Generating " + transaction);
                com.lab.concurrency.monitor.Monitor.getInstance().updateProducer(producerId, "PRODUCING");
                buffer.put(transaction);

                // Simulate variable production time
                Thread.sleep(random.nextInt(1000) + 500);
            }
        } catch (InterruptedException e) {
            System.out.println("[Producer-" + producerId + "] Interrupted. Shutting down.");
            Thread.currentThread().interrupt();
        }
    }
}
