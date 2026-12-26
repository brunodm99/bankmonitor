# SPEC-002-DATABASE — Database Management

**Project:** BankMonitor  
**Module:** Database  
**Status:** Implemented  
**Priority:** High

## 1. Objective

Define the requirements for persistent data storage in BankMonitor using a relational database.

The database must provide reliable storage, data consistency and efficient access to banking information.

## 2. Functional Requirements

| ID | Requirement | Description |
|---|---|---|
| FR-001 | Database connection | Establish connections to the configured database. |
| FR-002 | Data persistence | Store application data permanently. |
| FR-003 | Data retrieval | Retrieve previously stored records. |
| FR-004 | Data integrity | Maintain relationships and consistency between records. |
| FR-005 | Duplicate prevention | Prevent duplicate records through appropriate database constraints. |
| FR-006 | Schema management | Maintain the database schema and table definitions. |
| FR-007 | Connection management | Properly manage database connections and resources. |
| FR-008 | Error handling | Handle connection, query and persistence failures. |

## 3. Database Requirements

The database must support the following entities:

| Entity | Description |
|---|---|
| Accounts | Stores information about authorized bank accounts. |
| Transactions | Stores banking transactions associated with accounts. |
| Sessions | Stores the information required to manage banking sessions, when persistence is necessary. |

### Data Integrity

- Every transaction must belong to an existing account.
- Primary keys must uniquely identify records.
- Foreign keys must maintain relational integrity.
- Unique constraints must prevent duplicate transactions.
- Monetary values must use appropriate decimal types.

## 4. Security Requirements

| ID | Requirement | Description |
|---|---|---|
| SEC-001 | Credentials | Database credentials must be stored outside the source code. |
| SEC-002 | Access control | Use a dedicated database user with restricted permissions. |
| SEC-003 | Connection security | Protect database connections against unauthorized access. |
| SEC-004 | Sensitive data | Avoid storing unnecessary sensitive banking information. |
| SEC-005 | Logging | Never expose database passwords or sensitive information in logs. |

## 5. Configuration

### Environment Variables

| Variable | Description |
|---|---|
| `DB_HOST` | Database server hostname. |
| `DB_PORT` | Database server port. |
| `DB_NAME` | Database name. |
| `DB_USER` | Database username. |
| `DB_PASSWORD` | Database password. |

## 6. Technical Requirements

**Technologies:**

- Kotlin
- MariaDB
- JDBC
- SQL

The database access layer must remain independent of the application's business logic.

## 7. Error Handling

The application must handle:

- Database connection failures.
- Authentication failures.
- SQL execution errors.
- Constraint violations.
- Transaction rollback when necessary.
- Unexpected database disconnections.

## 8. Acceptance Criteria

- [ ] The application connects successfully to MariaDB.
- [ ] Database tables are created correctly.
- [ ] Data can be inserted and retrieved.
- [ ] Relationships between entities are maintained.
- [ ] Duplicate records are prevented.
- [ ] Database credentials are externalized.
- [ ] Connection resources are properly managed.
- [ ] Database errors are handled appropriately.

## 9. Out of Scope

- Database replication.
- High availability.
- Automatic backups.
- Database clustering.
- Data analytics.

These features may be addressed in future specifications.