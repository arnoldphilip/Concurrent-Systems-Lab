package com.juspay.concurrency.monitor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Collects and stores real-time statistics of the concurrency system.
 */
public class Monitor {
    private static final Monitor INSTANCE = new Monitor();

    private final AtomicInteger totalProduced = new AtomicInteger(0);
    private final AtomicInteger totalConsumed = new AtomicInteger(0);
    private final Map<Integer, String> producerStates = new ConcurrentHashMap<>();
    private final Map<Integer, String> consumerStates = new ConcurrentHashMap<>();
    private final List<String> logs = new ArrayList<>();
    private int bufferSize = 0;
    private int bufferCapacity = 0;

    private Monitor() {
    }

    public static Monitor getInstance() {
        return INSTANCE;
    }

    public void incrementProduced() {
        totalProduced.incrementAndGet();
    }

    public void incrementConsumed() {
        totalConsumed.incrementAndGet();
    }

    public void updateProducer(int id, String state) {
        producerStates.put(id, state);
    }

    public void updateConsumer(int id, String state) {
        consumerStates.put(id, state);
    }

    public synchronized void updateBuffer(int size, int capacity) {
        this.bufferSize = size;
        this.bufferCapacity = capacity;
    }

    public synchronized void addLog(String message) {
        if (logs.size() > 50)
            logs.remove(0);
        logs.add(message);
    }

    public synchronized String toJSON() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"bufferSize\":").append(bufferSize).append(",");
        sb.append("\"bufferCapacity\":").append(bufferCapacity).append(",");
        sb.append("\"totalProduced\":").append(totalProduced.get()).append(",");
        sb.append("\"totalConsumed\":").append(totalConsumed.get()).append(",");

        sb.append("\"producers\":{");
        producerStates.forEach((id, state) -> sb.append("\"").append(id).append("\":\"").append(state).append("\","));
        if (!producerStates.isEmpty())
            sb.setLength(sb.length() - 1);
        sb.append("},");

        sb.append("\"consumers\":{");
        consumerStates.forEach((id, state) -> sb.append("\"").append(id).append("\":\"").append(state).append("\","));
        if (!consumerStates.isEmpty())
            sb.setLength(sb.length() - 1);
        sb.append("},");

        sb.append("\"logs\":[");
        for (int i = 0; i < logs.size(); i++) {
            sb.append("\"").append(logs.get(i).replace("\"", "\\\"")).append("\"");
            if (i < logs.size() - 1)
                sb.append(",");
        }
        sb.append("]");
        sb.append("}");
        return sb.toString();
    }
}
