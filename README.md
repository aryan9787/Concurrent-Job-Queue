# Concurrent Job Queue Engine

[![Live Demo](https://img.shields.io/badge/Live-Demo-success?style=for-the-badge)](https://concurrent-job-queue-client.vercel.app/)

A concurrent job processing engine built using Java and Spring Boot that allows clients to submit, manage and execute background jobs asynchronously.

Instead of executing every task within the request-response cycle, the application stores jobs in a database-backed queue and processes them using background workers. Multiple jobs can be executed concurrently, with support for priority-based processing, retry handling and job status tracking.

I started this project to gain a better understanding of how background tasks are handled in real-world backend systems and to practically implement concepts such as multithreading, concurrency and asynchronous execution.

## Features

- Submit and manage jobs through REST APIs.
- Execute jobs asynchronously using background workers.
- Process multiple jobs concurrently.
- Manage jobs based on priority.
- Store jobs persistently in PostgreSQL.
- Track job execution status and timestamps.
- Automatically retry failed jobs within a configured retry limit.
- Store error messages for failed executions.
- Manage database schema using Flyway migrations.
- Monitor application health using Spring Boot Actuator.

## Tech Stack

| Component | Technology |
|---|---|
| Programming Language | Java 17 |
| Backend Framework | Spring Boot 3.5.16 |
| Database | PostgreSQL |
| ORM | Spring Data JPA, Hibernate |
| Concurrency | Java Multithreading |
| API Architecture | REST |
| Database Migration | Flyway |
| Build Tool | Maven |
| Monitoring | Spring Boot Actuator |
| Version Control | Git, GitHub |

## System Architecture

The application follows a layered architecture to keep API handling, business logic, database operations and job execution separate.

```mermaid
flowchart TD
    A[Client] --> B[REST API]
    B --> C[Controller Layer]
    C --> D[Service Layer]
    D --> E[Repository Layer]
    E --> F[(PostgreSQL Job Queue)]
    F --> G[Background Workers]
    G --> H[Worker 1]
    G --> I[Worker 2]
    G --> J[Worker N]
    H --> K[Job Execution Result]
    I --> K
    J --> K
    K --> L{Execution Successful?}
    L -->|Yes| M[Mark as Completed]
    L -->|No| N[Retry or Mark as Failed]
    M --> F
    N --> F
```

### Controller Layer

Handles incoming HTTP requests and provides endpoints for submitting jobs and accessing job-related information.

### Service Layer

Contains the business logic responsible for job creation, management, validation and status updates.

### Repository Layer

Handles database operations using Spring Data JPA and provides access to persisted job records.

### Background Workers

Pick up pending jobs from the database and execute them independently of incoming HTTP requests.

### PostgreSQL

Acts as both the persistent storage system and the backing store for the job queue.

## How It Works

### 1. Job Submission

A client submits a job containing information such as the job name, type, payload and priority through a REST API.

### 2. Job Persistence

The backend stores the job in PostgreSQL with its initial status, creation timestamp and retry configuration.

Since jobs are stored in a database rather than only in memory, job records are retained even if the application restarts.

### 3. Job Scheduling

Background workers check the queue for pending jobs that are available for execution.

### 4. Concurrent Execution

Multiple jobs can be processed concurrently using Java's multithreading capabilities.

This separates time-consuming operations from the main request-response cycle and allows the application to handle other requests while jobs are being processed.

### 5. Status Update

Once execution finishes, the application updates the job status and records relevant execution timestamps.

### 6. Failure Handling

If a job fails, the application records the error and checks whether the job is eligible for another execution attempt.

Jobs that exhaust their retry limit are marked as failed.

## Job Lifecycle

A typical job moves through the following states:

```mermaid
stateDiagram-v2
    [*] --> Pending
    Pending --> Running
    Running --> Completed
    Running --> Failed
    Failed --> Pending: Retry available
    Completed --> [*]
    Failed --> [*]: Retry limit reached
```

| State | Description |
|---|---|
| Pending | Job has been submitted and is waiting for execution |
| Running | Job is currently being executed |
| Completed | Job has finished successfully |
| Failed | An error occurred during execution |

## Database Design

The main entity in the application is the Job entity, which stores the information required to manage a job throughout its lifecycle.

| Field | Description |
|---|---|
| id | Unique identifier for the job |
| name | Name of the job |
| jobType | Type of task to execute |
| payload | Input data required for execution |
| status | Current execution status |
| priority | Execution priority |
| createdAt | Job creation timestamp |
| startedAt | Job execution start time |
| completedAt | Job completion time |
| retryCount | Number of retry attempts |
| maxRetries | Maximum allowed retry attempts |
| errorMessage | Details of an execution failure |

Storing this information makes it possible to track the progress of jobs, inspect failures and maintain execution history.

## Project Structure

The backend is organised using a layered Spring Boot architecture.

    Concurrent-Job-Queue/
    |
    ├── src/
    │   ├── main/
    │   │   ├── java/
    │   │   │   └── Application packages
    │   │   │       ├── Controller layer
    │   │   │       ├── Service layer
    │   │   │       ├── Repository layer
    │   │   │       ├── Job entity
    │   │   │       └── Job processing logic
    │   │   └── resources/
    │   │       └── application.properties
    │   └── test/
    |
    ├── pom.xml
    ├── Dockerfile
    ├── .gitignore
    └── README.md

## Running Locally

### Prerequisites

Make sure the following are installed:

- Java 17 or above
- Maven
- PostgreSQL
- Git
- Docker (optional)

### 1. Clone the Repository

```bash
git clone https://github.com/aryan9787/Concurrent-Job-Queue.git
cd Concurrent-Job-Queue
```

### 2. Set Up PostgreSQL

Create a database for the application.

```sql
CREATE DATABASE jobqueue;
```

### 3. Configure Environment Variables

Configure the database connection according to your local PostgreSQL setup.

```env
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/jobqueue
SPRING_DATASOURCE_USERNAME=your_username
SPRING_DATASOURCE_PASSWORD=your_password
```

Database credentials should be configured through environment variables rather than committed to the repository.

### 4. Build the Application

```bash
mvn clean install
```

### 5. Start the Application

```bash
mvn spring-boot:run
```

The application can be accessed at:

    http://localhost:8080

## Use Cases

A background job processing system like this can be extended to handle tasks such as:

- Sending emails and notifications.
- Processing uploaded documents.
- Generating reports.
- Processing images and files.
- Running data processing tasks.
- Handling external API requests.
- Generating vector embeddings for AI applications.
- Performing background database operations.

## What I Learned

Building this project helped me understand several backend and system design concepts beyond basic CRUD applications.

- Java multithreading and concurrent execution.
- Synchronous vs asynchronous processing.
- Background worker architecture.
- Designing a persistent job queue.
- Managing job execution states.
- Handling failures and retry attempts.
- Database transactions and persistence.
- Layered architecture in Spring Boot.
- Environment-based application configuration.
- Containerization and backend deployment.

One of the main takeaways from this project was understanding why certain operations should be separated from the main HTTP request-response cycle and how background workers can help manage such operations.

## Author

**Aryan Singh**

Master of Computer Applications (MCA)

Department of Computer Science, University of Delhi

[GitHub](https://github.com/aryan9787)
