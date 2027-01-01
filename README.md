# Payment Reconciliation Service

An event-driven service that reconciles incoming payment events against a bank ledger. Payments are published to Kafka, consumed by a Spring Boot service, matched against a PostgreSQL ledger, and exposed through a REST API.

Built with Java 21, Spring Boot, Apache Kafka, PostgreSQL, React, Docker and Testcontainers.

![Reconciliation dashboard](https://github.com/user-attachments/assets/6af703e4-9327-4d81-a78f-b26e656fc863)

## What it does

Every payment event is compared with the ledger and gets one of four results:

| Status | Meaning |
| --- | --- |
| MATCHED | Amount and currency agree with the ledger |
| MISMATCHED | The transaction exists, but the amount or currency differs |
| MISSING | The ledger has no such transaction |
| DUPLICATE | The same transaction was already reconciled under another event |

## Architecture

1. A client sends `POST /payments` with a payment event.
2. The service publishes the event to the Kafka topic `payments`, keyed by `transactionId`.
3. A Kafka consumer reads the event and compares it with the `ledger_entry` table in PostgreSQL.
4. The result is stored in the `recon_result` table.
5. `GET /results?status=...` returns results by status.

## Design decisions

- **Idempotent consumption.** Each event has a unique `eventId`. If Kafka redelivers an event, the consumer detects the existing result and skips it.
- **Partition key.** Events use `transactionId` as the key, so all events for one transaction go to the same partition and are processed in order. The topic has 3 partitions.
- **Retries and dead-letter topic.** A failing message is retried 3 times, one second apart, then moved to `payments-dlt` so it cannot block the queue.
- **Transactional processing.** Matching and saving the result happen in one database transaction.

## Tech stack

Java 21, Spring Boot, Spring Kafka, Spring Data JPA, PostgreSQL, Apache Kafka, Docker Compose, JUnit 5, Testcontainers, GitHub Actions, React, Vite.

## Run it locally

You need JDK 21 and Docker.

Start Kafka and PostgreSQL:

```bash
docker compose up -d
```

Start the application:

```bash
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

If PostgreSQL rejects your time zone:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.jvmArguments=-Duser.timezone=Asia/Kolkata"
```

## Try it

The ledger starts with two entries: `T1` (500 INR) and `T2` (900 INR).

Send a payment (Bash syntax):

```bash
curl -X POST localhost:8080/payments -H "Content-Type: application/json" -d '{"eventId":"E1","transactionId":"T1","amount":500,"currency":"INR"}'
```

Read results:

```bash
curl "localhost:8080/results?status=MATCHED"
```

To see each outcome:

- `E1` for `T1` with 500 gives MATCHED.
- `E2` for `T1` again gives DUPLICATE.
- `E3` for `T2` with 100 gives MISMATCHED.
- `E4` for `T99` gives MISSING.

## Dashboard

A React dashboard sends payments and shows results by status, refreshing every 2 seconds. With Spring Boot running:

```bash
cd frontend
npm install
npm run dev
```

Then open http://localhost:5173.

## Tests

```bash
./mvnw test
```

Integration tests start real Kafka and PostgreSQL containers with Testcontainers, so Docker must be running. They cover all four outcomes end to end: MATCHED, MISMATCHED, MISSING and DUPLICATE. GitHub Actions runs them on every push and pull request.