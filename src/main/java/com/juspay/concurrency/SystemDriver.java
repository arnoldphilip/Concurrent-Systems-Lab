package com.juspay.concurrency;

import com.juspay.concurrency.buffer.BoundedBuffer;
import com.juspay.concurrency.consumer.PaymentConsumer;
import com.juspay.concurrency.monitor.RestServer;
import com.juspay.concurrency.producer.TransactionProducer;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Main driver for the concurrency project.
 * Orchestrates producers and consumers using ExecutorService.
 */
public class SystemDriver {
    private static final int BUFFER_CAPACITY = 10;
    private static final int PRODUCER_COUNT = 3;
    private static final int CONSUMER_COUNT = 5;
    private static final int RUN_DURATION_SEC = 30;
    private static final int PORT = 8081;

    public static void main(String[] args) {
        System.out.println("=== Starting Juspay-Aligned Concurrency System ===");
        System.out.println("Config: Producers=" + PRODUCER_COUNT + ", Consumers=" + CONSUMER_COUNT + ", Buffer="
                + BUFFER_CAPACITY);

        RestServer server = new RestServer(PORT);
        try {
            server.start();
        } catch (IOException e) {
            System.err.println("Failed to start monitoring server: " + e.getMessage());
        }

        BoundedBuffer buffer = new BoundedBuffer(BUFFER_CAPACITY);
        ExecutorService executor = Executors.newFixedThreadPool(PRODUCER_COUNT + CONSUMER_COUNT);

        // Submit Producers
        for (int i = 1; i <= PRODUCER_COUNT; i++) {
            executor.submit(new TransactionProducer(buffer, i));
        }

        // Submit Consumers
        for (int i = 1; i <= CONSUMER_COUNT; i++) {
            executor.submit(new PaymentConsumer(buffer, i));
        }

        // Run for a fixed duration
        try {
            TimeUnit.SECONDS.sleep(RUN_DURATION_SEC);
        } catch (InterruptedException e) {
            System.err.println("Main execution interrupted.");
        }

        // Graceful Shutdown
        shutdownAndAwaitTermination(executor);
        System.out.println("=== System Shutdown Complete ===");
    }

    private static void shutdownAndAwaitTermination(ExecutorService pool) {
        System.out.println("Initiating graceful shutdown...");
        pool.shutdown(); // Disable new tasks from being submitted
        try {
            // Wait for existing tasks to terminate
            if (!pool.awaitTermination(5, TimeUnit.SECONDS)) {
                pool.shutdownNow(); // Cancel currently executing tasks
                // Wait a while for tasks to respond to being cancelled
                if (!pool.awaitTermination(5, TimeUnit.SECONDS)) {
                    System.err.println("Pool did not terminate");
                }
            }
        } catch (InterruptedException ie) {
            // (Re-)Cancel if current thread also interrupted
            pool.shutdownNow();
            // Preserve interrupt status
            Thread.currentThread().interrupt();
        }
    }
}
