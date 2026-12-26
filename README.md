# BankMonitor

**Personal banking monitoring application built with Kotlin.**

BankMonitor is a personal banking monitoring application designed to centralize and manage financial information from multiple banking institutions through the [Enable Banking API](https://enablebanking.com/).

The project aims to automate the retrieval and synchronization of bank account information and transactions, providing a centralized and persistent record of financial activity.

## Features

- **Bank integration:** Connect to financial institutions through Enable Banking.
- **Account management:** Retrieve and manage authorized bank accounts.
- **Transaction synchronization:** Retrieve and store banking transactions.
- **Automated updates:** Periodically synchronize banking information.
- **Persistent storage:** Store accounts and transactions in a MariaDB database.
- **Session management:** Handle banking sessions and authorization workflows.
- **External configuration:** Manage application settings and sensitive credentials through environment variables.
- **Extensible architecture:** Modular structure designed to facilitate future improvements and integrations.

## Tech Stack

| Technology | Purpose |
|---|---|
| Kotlin | Primary programming language |
| Ktor CIO | HTTP client |
| kotlinx.serialization | JSON serialization |
| MariaDB | Database |
| Enable Banking API | Open Banking integration |
| Gradle | Build automation |

## Architecture

BankMonitor follows a modular architecture with clear separation of responsibilities.

The main components include:

- **Banking Integration:** Communication with Enable Banking and financial institutions.
- **Authentication:** Management of application credentials and banking authorization.
- **Session Management:** Handling authorized banking sessions.
- **Data Retrieval:** Fetching account information and transactions.
- **Persistence:** Storing and retrieving financial data from MariaDB.

## Requirements

Before running the application, make sure you have:

- JDK 21 or compatible version configured for the project.
- MariaDB Server.
- Gradle Wrapper (included in the repository).
- An Enable Banking developer account.
- Enable Banking application credentials and a private key.

## Configuration

BankMonitor uses environment variables to manage sensitive configuration.

Create a `project.env` file in the project root:

```env
DB_HOST=localhost
DB_PORT=3306
DB_NAME=bankmonitor
DB_USER=your_database_user
DB_PASSWORD=your_database_password
BANKMONITOR_API_KEY=your_bankmonitor_api_key
```

Configure the following environment variables for Enable Banking:

```env
ENABLE_BANKING_APP_ID=your_application_id
ENABLE_BANKING_PRIVATE_KEY_PATH=/path/to/private/key.pem
```

**Important:** Never commit environment files, private keys or credentials to version control.

## Building

Clone the repository:

```bash
git clone https://github.com/YOUR_USERNAME/BankMonitor.git
cd BankMonitor
```

Build the project:

```bash
./gradlew build
```

## Project Status

BankMonitor is currently under active development.

Features and architecture are being implemented incrementally, with a focus on maintainability, reliability, security and extensibility.

## Security

BankMonitor handles sensitive financial information and authentication credentials.

The project follows these security principles:

- Keep private keys and credentials outside version control.
- Use environment variables for sensitive configuration.
- Restrict database access to authorized users.
- Use secure communication with external banking services.
- Avoid exposing sensitive financial information in application logs.

## Disclaimer

BankMonitor is an independent personal project and is not affiliated with, endorsed by or officially associated with Enable Banking or any financial institution.

It is intended for personal use and educational purposes.

## License

This project is licensed under the **GNU General Public License v3.0 (GPL-3.0)**.

You are free to use, study, modify and distribute this software under the terms of the license.

Any distributed modified version must also be licensed under GPL-3.0.

See the [LICENSE](LICENSE) file for the full license text.