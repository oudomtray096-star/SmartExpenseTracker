# Smart Expense Tracker – Architecture Documentation

## 1. Architecture Overview

This project uses:

- **Clean Architecture** – Separates the application into independent layers.
- **MVVM (Model-View-ViewModel)** – Separates UI from presentation logic.
- **Repository Pattern** – Manages data access and separates data sources from business logic.
- **Room Database** – Stores data locally on the Android device.
- **Jetpack Compose** – Builds the Android user interface.

## 2. Architecture Layers

### A. Presentation Layer (UI Layer)

**Responsibility:** Display information and handle user interactions.

Technologies:
- Jetpack Compose
- ViewModel
- StateFlow

Main components:
- Screens
- UI Components
- Navigation
- ViewModels
- UI States

### B. Domain Layer

**Responsibility:** Contains the core business logic of the application.

Main components:
- Models – Core application data models.
- UseCases – Define individual business operations.
- Repository Interfaces – Define contracts for data access.

Examples:
- AddTransactionUseCase
- GetTransactionsUseCase
- DeleteTransactionUseCase
- UpdateTransactionUseCase

### C. Data Layer

**Responsibility:** Manages data sources and implements data operations.

Main components:
- Entities – Define Room database tables.
- DAO – Define database queries.
- Database – Configure the Room database.
- Repository Implementations – Implement domain repository interfaces.
- Mappers – Convert between data models.

## 3. Architecture Workflow

### Data Flow

1. User interacts with the Compose UI.
2. UI sends an event to the ViewModel.
3. ViewModel calls the appropriate UseCase.
4. UseCase executes business rules.
5. UseCase calls the Repository Interface.
6. Repository Implementation communicates with the DAO.
7. DAO performs database operations through Room.
8. Data returns to the ViewModel.
9. ViewModel updates the UI State.
10. Compose observes the new state and updates the screen.

## 4. Room Database Components

| Component | Responsibility |
|---|---|
| Entity | Defines database table structure |
| DAO | Defines database queries and operations |
| Database | Creates and manages the database |
| Relation | Defines relationships between entities |
| Foreign Key | Connects related database tables |
| TypeConverter | Converts unsupported data types |

## 5. CRUD Operations

| Operation | Description | Room Annotation |
|---|---|---|
| Create | Insert new transaction | @Insert |
| Read | Retrieve transactions | @Query |
| Update | Modify transaction | @Update |
| Delete | Remove transaction | @Delete |

## 6. Project Design Principles

- Single Responsibility Principle (SRP)
- Separation of Concerns
- Dependency Inversion Principle (DIP)
- Reusability
- Maintainability
- Testability

## 7. Important Notes

- UI must not directly access Room Database.
- ViewModel should communicate with the Domain Layer.
- Domain Layer should not depend on Android framework or Room.
- Repository Implementation belongs in the Data Layer.
- Database queries belong in DAO.
- Business rules belong in the Domain Layer.

## 8. Technology Stack

- Language: Kotlin
- UI Framework: Jetpack Compose
- Architecture: Clean Architecture + MVVM
- Data Access: Repository Pattern
- Local Database: Room
- Asynchronous Programming: Kotlin Coroutines
- Reactive Data: Flow / StateFlow

---

**Architecture Summary:**

Presentation Layer → Domain Layer → Data Layer → Room Database

The main goal is to build a modular, maintainable, scalable, and testable Android application.
