# Concurrency System Lab - Production-Grade Implementation

This project demonstrates a production-grade Producer-Consumer implementation using Core Java concurrency primitives. It simulates a high-throughput system where multiple producers generate transactions and multiple consumers process them.

## Key Features
- **Producer-Consumer Pattern**: Implemented from scratch using `synchronized`, `wait()`, and `notifyAll()`.
- **Thread Management**: Uses `ExecutorService` (Fixed Thread Pool) for controlled parallel execution.
- **Graceful Shutdown**: Ensures all threads are interrupted and terminated safely.
- **Thread Safety**: Protects shared state in the `BoundedBuffer` to prevent race conditions.
- **Zero External Dependencies**: Uses only Core Java primitives (no `BlockingQueue`).

## Architecture
- `Transaction`: Model representing a payment request.
- `BoundedBuffer`: Thread-safe shared resource for transaction queuing.
- `TransactionProducer`: Logic for generating and adding transactions.
- `PaymentConsumer`: Logic for removing and processing transactions.
- `SystemDriver`: Entry point and coordinator.

## How to Run
From the root directory:

```bash
# Compile
javac -d bin src/main/java/com/lab/concurrency/model/*.java src/main/java/com/lab/concurrency/buffer/*.java src/main/java/com/lab/concurrency/monitor/*.java src/main/java/com/lab/concurrency/producer/*.java src/main/java/com/lab/concurrency/consumer/*.java src/main/java/com/lab/concurrency/*.java

# Run
java -cp bin com.lab.concurrency.SystemDriver
```

## Observations
- Watch for "Buffer Full" or "Buffer Empty" messages to see blocking in action.
- The system runs for 30 seconds by default and then initiates a graceful shutdown.
