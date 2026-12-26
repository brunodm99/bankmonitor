# SPEC-003-BANK-SYNC-SERVICE — Bank Synchronization Service

**Project:** BankMonitor  
**Module:** Synchronization  
**Component:** BankSyncService  
**Status:** Implemented  
**Priority:** High

## 1. Objective

Implement a service responsible for synchronizing banking transactions between Enable Banking and the local MariaDB database.

The service retrieves transactions from an authorized banking account, persists new records and registers the synchronization results.

## 2. Responsibilities

| ID | Responsibility | Description |
|---|---|---|
| BR-001 | Transaction retrieval | Retrieve transactions from Enable Banking. |
| BR-002 | Transaction persistence | Store retrieved transactions using TransactionRepository. |
| BR-003 | Duplicate prevention | Prevent duplicate transactions using database constraints and INSERT IGNORE. |
| BR-004 | Synchronization history | Register synchronization results using SyncHistoryRepository. |
| BR-005 | Result reporting | Return synchronization statistics through SyncResult. |

## 3. Synchronization Workflow

The service exposes the following operation:

`synchronize(accountUid)`

Execution flow:

1. Receive the banking account UID.
2. Request transactions through Enable Banking.
3. Receive and deserialize the transaction response.
4. Persist transactions using `TransactionRepository.saveAll()`.
5. Obtain the number of newly inserted transactions.
6. Register the synchronization result as `SUCCESS` using `SyncHistoryRepository`.
7. Return a `SyncResult` containing synchronization statistics.

## 4. Dependencies

| Component | Responsibility |
|---|---|
| Enable Banking Client | Retrieve banking transactions. |
| TransactionRepository | Persist transactions in MariaDB. |
| SyncHistoryRepository | Register synchronization history. |

## 5. Data Flow

```text
BankSyncService
       |
       v
Enable Banking Client
       |
       v
Get Transactions
       |
       v
TransactionRepository
       |
       v
MariaDB
       |
       v
SyncHistoryRepository
       |
       v
SyncResult
```

## 6. Synchronization Result

The service returns a `SyncResult` containing information about the synchronization operation.

The result includes:

- Number of transactions received.
- Number of transactions inserted.

The difference between received and inserted transactions allows identifying records that were already present in the database.

## 7. Data Integrity

- Existing transactions must not be duplicated.
- Transaction persistence must use the repository layer.
- Synchronization results must be registered in the database.
- The number of inserted transactions must reflect actual database insertions.

## 8. Error Handling

The service must account for failures originating from:

- Enable Banking API requests.
- Transaction deserialization.
- Database persistence.
- Synchronization history registration.

Failed operations must not be reported as successful.

## 9. Acceptance Criteria

- [ ] Transactions can be retrieved from Enable Banking.
- [ ] Transactions are persisted through TransactionRepository.
- [ ] Duplicate transactions are ignored.
- [ ] Newly inserted transaction counts are returned.
- [ ] Synchronization history is registered.
- [ ] A SyncResult is returned after successful synchronization.
- [ ] Errors are properly propagated or handled.

## 10. Out of Scope

- Automatic scheduling.
- Periodic synchronization.
- Dashboard-triggered synchronization.
- Real-time notifications.
- Automatic authorization renewal.

These responsibilities belong to other application components.