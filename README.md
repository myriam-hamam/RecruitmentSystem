# Recruitment System

[![CI](https://github.com/myriam-hamam/RecruitmentSystem/actions/workflows/ci.yml/badge.svg)](https://github.com/myriam-hamam/RecruitmentSystem/actions/workflows/ci.yml)

A console-based recruitment management system in Java. Candidates and recruiters can register and log in, and all data is persisted to a local file between runs. The project focuses on object-oriented design.

## Features

- Register as a **candidate** (with a target position) or a **recruiter** (with a company)
- Log in with email and password (email is case-insensitive)
- List, sort and filter users by type; keyword search by name or email
- Save and reload all data from `recruitment_data.dat`

## Design

| Element | Where | Why |
|---|---|---|
| Abstract base class + inheritance | `User` → `Candidate`, `Recruiter` | Shared identity and authentication, role-specific details |
| Factory | `UserFactory` | One place that validates input and creates the right user type |
| Singleton | `RecruitmentSystem.getInstance()` | A single in-memory store shared by the app |
| Service | `LoginService` | Console-facing wrapper; authentication itself lives in `RecruitmentSystem.login` |
| Persistence | Java serialization | Simple file storage with no external database |

```mermaid
classDiagram
    class User {
        <<abstract>>
        #name
        #email
        -passwordHash
        +checkPassword(password) bool
        +getDetails()* String
    }
    User <|-- Candidate
    User <|-- Recruiter
    UserFactory ..> User : creates
    UserFactory ..> Validator : validates
    RecruitmentSystem o-- User
    LoginService --> RecruitmentSystem
    User ..> PasswordHasher
```

## Security notes

- Passwords are never stored in plain text: they are hashed with salted **PBKDF2-HMAC-SHA256** (JDK only, no external libraries) and compared in constant time.
- Input is validated before a user is created: non-empty name, a valid email format (any domain, e.g. `.edu.eg`), and a password of at least 8 characters.

## Run locally

Requires **Java 21** and **Maven**.

```bash
git clone https://github.com/myriam-hamam/RecruitmentSystem.git
cd RecruitmentSystem
mvn -q compile exec:java -Dexec.mainClass=com.myriam.recruitment.recruitmentsystem.NewMain
```

## Tests

```bash
mvn test
```

JUnit 5 tests cover password hashing, email validation, the user factory, login, and save/load. They run on every push via GitHub Actions.

## Limitations and next steps

- Console UI only; a REST API layer (e.g. Spring Boot) would be the natural next step
- Java serialization is not suitable for production storage; a relational database would replace it
- Search is a simple substring match on name and email
