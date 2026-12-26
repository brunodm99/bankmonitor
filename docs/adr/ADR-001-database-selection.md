# ADR-001 — Database Selection

**Project:** BankMonitor  
**Status:** Accepted  
**Date:** 2026-12-26

## 1. Context

BankMonitor requires persistent storage for banking information, including authorized accounts and financial transactions.

The application needs a relational database capable of maintaining data integrity, supporting SQL queries and handling structured financial information.

The database must also be suitable for self-hosted deployment.

## 2. Decision

MariaDB was selected as the relational database management system for BankMonitor.

The application will communicate with MariaDB through JDBC.

## 3. Reasons

The decision was based on the following considerations:

- Open-source database management system.
- Relational data model.
- ACID transaction support.
- Foreign key and constraint support.
- Compatibility with Kotlin and JVM applications.
- SQL compatibility with MySQL.
- Suitable for self-hosted environments.
- Low resource requirements for the project's expected workload.

## 4. Alternatives Considered

### PostgreSQL

Advantages:
- Advanced relational capabilities.
- Strong data integrity.
- Excellent SQL support.

Disadvantages:
- Introduces a different database ecosystem.
- No specific requirement currently justifies choosing it over MariaDB.

### SQLite

Advantages:
- Lightweight.
- No separate database server.
- Simple deployment.

Disadvantages:
- Less suitable for the planned multi-component application architecture.
- More limited concurrency characteristics for this use case.

### MySQL

Advantages:
- Mature relational database.
- Broad ecosystem.
- Excellent JVM compatibility.

Disadvantages:
- MariaDB already satisfies the project's requirements.

## 5. Consequences

### Positive

- Centralized persistent storage.
- Relational integrity between accounts and transactions.
- Support for SQL queries and transactions.
- Easy integration with Kotlin through JDBC.
- Suitable for self-hosted deployment.

### Negative

- Requires a running database server.
- Requires database connection management.
- Requires maintenance and backup procedures.
- Introduces an external infrastructure dependency.

## 6. Implementation

- Database engine: MariaDB.
- Database communication: JDBC.
- Credentials: Environment variables.
- Schema: Relational SQL tables.
- Database user: Dedicated application account with restricted permissions.

## 7. References

- SPEC-002-DATABASE.md