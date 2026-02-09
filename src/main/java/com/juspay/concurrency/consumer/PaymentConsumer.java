package com.juspay.concurrency.consumer;

import com.juspay.concurrency.buffer.BoundedBuffer;
import com.juspay.concurrency.model.Transaction;
import java.util.Random;

/**
 * Simulates a consumer that processes payment transactions (e.g., calling a
 * bank API).
 */
public class PaymentConsumer implements Runnable {
    private final BoundedBuffer buffer;
    private final int consumerId;
    private final Random random = new Random();

    public PaymentConsumer(BoundedBuffer buffer, int consumerId) {
        this.buffer = buffer;
        this.consumerId = consumerId;
    }

    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                com.juspay.concurrency.monitor.Monitor.getInstance().updateConsumer(consumerId, "WAITING");
                Transaction transaction = buffer.take();

                System.out.println("[Consumer-" + consumerId + "] Processing " + transaction.getId());
                com.juspay.concurrency.monitor.Monitor.getInstance().updateConsumer(consumerId, "PROCESSING");

                // Simulate backend processing time (e.g., bank latency)
                Thread.sleep(random.nextInt(2000) + 1000);

                transaction.setStatus("SUCCESS");
                System.out.println("[Consumer-" + consumerId + "] Completed " + transaction.getId());
            }
        } catch (InterruptedException e) {
            System.out.println("[Consumer-" + consumerId + "] Interrupted. Shutting down.");
            Thread.currentThread().interrupt();
        }
    }
}
