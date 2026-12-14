# Employee Management System

A console-based Employee Management System built with Java. The application provides a menu-driven interface for managing employees and departments, featuring input validation, generated identifiers, CSV-based persistence, and a layered architecture built around separation of concerns and dependency injection.

## Overview

The system supports employee and department management through a command-line interface.

**Core capabilities:**

- Register, view, update, transfer, and delete employees.
- Register, view, update, and delete departments.
- Search for records by ID and retrieve employees by department.
- Filter and sort employee and department records.
- Persist application data locally using CSV files.
- Handle invalid input and application errors without terminating the menu loop.

The project uses Java and Maven with lightweight dependencies. It does not require a database, web server, or application framework.

## Features

### Employee Management

- List all employees and retrieve individual records by UUID.
- Retrieve employees assigned to a specific department.
- Register employees with personal and employment information.
- Partially update employee records; omitted fields retain their existing values.
- Transfer employees between departments.
- Delete employees with confirmation.
- Prevent duplicate employee names and email addresses.
- Automatically generate employee UUIDs and employee numbers.

### Department Management

- List all departments and retrieve individual records by UUID.
- Register departments with names, descriptions, and active status.
- Partially update department information.
- Delete departments with confirmation.
- Prevent duplicate department names.
- Automatically generate department UUIDs and department codes.

### Validation and Error Handling

- Required-field validation during registration.
- At-least-one-field validation during updates.
- Email format validation.
- Philippine mobile number validation (`09XXXXXXXXX` or `+639XXXXXXXXX`).
- Field-length validation for names, emails, phone numbers, and descriptions.
- Domain-specific exceptions for missing records and duplicate entries.
- Console-level exception handling that allows the application to continue running after invalid operations.

### CSV Persistence

- Employee records are stored in `data/employees.csv`.
- Department records are stored in `data/departments.csv`.
- Missing data files are created automatically during startup.
- File updates use temporary files and move operations for safer replacement.
- Runtime data is excluded from version control through `.gitignore`.

## Tech Stack

| Technology    | Purpose                         |
| ------------- | ------------------------------- |
| Java 25       | Core application language       |
| Maven         | Build and dependency management |
| Lombok        | Boilerplate reduction           |
| JUnit Jupiter | Unit testing                    |
| Mockito       | Mocking service dependencies    |
| CSV           | Local file-based persistence    |

## Architecture

The application follows a layered architecture that separates console interaction, business logic, persistence, and data transformation.

```text
Main
└── EmployeeManagementApplication
    ├── CLI
    │   ├── EmployeeMenu
    │   ├── DepartmentMenu
    │   ├── InputReader
    │   └── ConsoleFormatter
    │
    ├── Service
    │   ├── EmployeeService
    │   └── DepartmentService
    │
    ├── Repository
    │   ├── EmployeeRepository
    │   ├── DepartmentRepository
    │   ├── FileEmployeeRepository
    │   └── FileDepartmentRepository
    │
    ├── Mapper
    │   ├── Input Mappers
    │   └── File Mappers
    │
    ├── Validation
    ├── Specification
    ├── Sorting
    ├── DTO
    ├── Domain
    └── Exception
```

### Layer Responsibilities

| Package                  | Responsibility                                                           |
| ------------------------ | ------------------------------------------------------------------------ |
| `com.doj0`               | Application entry point                                                  |
| `com.doj0.application`   | Application initialization, dependency wiring, and top-level menu loop   |
| `com.doj0.cli`           | Console input, menus, and output formatting                              |
| `com.doj0.service`       | Business operations, validation orchestration, and identifier generation |
| `com.doj0.repository`    | Repository contracts and CSV-backed implementations                      |
| `com.doj0.mapper.input`  | Converts raw CLI input into typed application DTOs                       |
| `com.doj0.mapper.file`   | Converts domain objects to and from CSV records                          |
| `com.doj0.domain.model`  | Core domain entities: `Employee` and `Department`                        |
| `com.doj0.domain.enums`  | Employment types, employment statuses, and sorting options               |
| `com.doj0.dto`           | Input and application data transfer objects                              |
| `com.doj0.validation`    | Field and business-input validation                                      |
| `com.doj0.specification` | Reusable predicate-based filtering conditions                            |
| `com.doj0.sorting`       | Sorting logic and comparators                                            |
| `com.doj0.exception`     | Application-specific exceptions                                          |

### Application Flow

```text
Main
  |
  v
EmployeeManagementApplication
  |
  v
EmployeeMenu / DepartmentMenu
  |
  v
InputReader
  |
  v
Input DTO
  |
  v
Input Mapper
  |
  v
Application DTO
  |
  v
Service Layer
  |
  v
Repository Interface
  |
  v
CSV Repository Implementation
  |
  v
CSV Files
```

The CLI collects raw user input and delegates parsing and conversion to input mappers. Services coordinate business operations and repository access. Repositories handle data persistence, while the CLI formats and displays operation results.

Exceptions raised by the service and mapping layers are handled at the menu boundary and displayed through `ConsoleFormatter`.

## Project Structure

```text
employee-management-system/
├── pom.xml
├── README.md
├── .gitignore
├── data/
│   ├── employees.csv
│   └── departments.csv
└── src/
    ├── main/java/com/doj0/
    │   ├── Main.java
    │   ├── application/
    │   │   └── EmployeeManagementApplication.java
    │   ├── cli/
    │   │   ├── EmployeeMenu.java
    │   │   ├── DepartmentMenu.java
    │   │   ├── InputReader.java
    │   │   └── ConsoleFormatter.java
    │   ├── domain/
    │   │   ├── enums/
    │   │   │   ├── EmploymentStatus.java
    │   │   │   ├── EmploymentType.java
    │   │   │   └── sorting/
    │   │   └── model/
    │   │       ├── Department.java
    │   │       └── Employee.java
    │   ├── dto/
    │   │   ├── department/
    │   │   │   ├── application/
    │   │   │   └── input/
    │   │   └── employee/
    │   │       ├── application/
    │   │       └── input/
    │   ├── exception/
    │   ├── mapper/
    │   │   ├── file/
    │   │   └── input/
    │   ├── repository/
    │   │   ├── FileRepository.java
    │   │   ├── department/
    │   │   └── employee/
    │   ├── service/
    │   ├── sorting/
    │   ├── specification/
    │   └── validation/
    └── test/java/com/doj0/service/
        ├── DepartmentServiceTest.java
        └── EmployeeServiceTest.java
```

The `data/` directory is generated at runtime and is excluded from Git.

## Getting Started

### Prerequisites

- JDK 25 or newer
- Maven 3.9 or newer

### Compile

```powershell
mvn clean compile
```

### Run

```powershell
java -cp target/classes com.doj0.Main
```

Alternatively, run `com.doj0.Main` directly from your IDE.

On the first startup, the application automatically creates the following files if they do not exist:

```text
data/
├── employees.csv
└── departments.csv
```

### Run Tests

```powershell
mvn test
```

Run individual service test classes:

```powershell
mvn -Dtest=EmployeeServiceTest,DepartmentServiceTest test
```

## Usage

### Main Menu

```text
=== Employee Management System ===
  1. Employee management
  2. Department management
  0. Exit
```

### Employee Management Menu

```text
=== Employee Management ===
  1. List employees
  2. Find employee by ID
  3. Find employees by department
  4. Register employee
  5. Update employee
  6. Transfer employee to department
  7. Delete employee
  0. Back
```

### Department Management Menu

```text
=== Department Management ===
  1. List departments
  2. Find department by ID
  3. Register department
  4. Update department
  5. Delete department
  0. Back
```

### Input Formats

| Input             | Expected Format          | Example                                |
| ----------------- | ------------------------ | -------------------------------------- |
| IDs               | UUID                     | `22222222-2222-2222-2222-222222222222` |
| Date hired        | `YYYY-MM-DD`             | `2025-06-15`                           |
| Employment type   | Enum value               | `FULL_TIME`                            |
| Employment status | Enum value               | `ACTIVE`                               |
| Phone number      | Philippine mobile format | `09171234567`                          |
| Email             | Standard email format    | `jane.doe@example.com`                 |
| Confirmation      | `y` or `n`               | `y`                                    |

Supported employment types: `FULL_TIME`, `PART_TIME`, `CONTRACTUAL`, `INTERN`.

Supported employment statuses: `ACTIVE`, `INACTIVE`.

### Example Walkthrough

1. Open Department Management from the main menu.
2. Select the department registration option.
3. Enter the department details:
   - Name: `Engineering`
   - Description: `Builds and maintains software`
   - Active: `y`
4. Copy the generated department ID.
5. Return to the main menu and open Employee Management.
6. Select the employee registration option.
7. Enter the employee details:

   | Field             | Example                   |
   | ----------------- | ------------------------- |
   | First name        | Jane                      |
   | Last name         | Doe                       |
   | Email             | jane.doe@example.com      |
   | Phone number      | 09171234567               |
   | Employment type   | FULL_TIME                 |
   | Employment status | ACTIVE                    |
   | Department ID     | Generated department UUID |
   | Date hired        | 2025-06-15                |

8. List employees or retrieve the newly registered employee by ID.

## Data Persistence

The application uses CSV files for local data storage.

### Employee CSV Structure

```csv
id,employeeNumber,fname,lname,email,phoneNumber,employmentType,employmentStatus,departmentId,dateHired,createdAt,updatedAt
```

### Department CSV Structure

```csv
id,code,name,description,active,createdAt,updatedAt
```

Data files are stored relative to the application's working directory.

To reset application data, stop the application and delete the `data/` directory.

## Business Rules

### Employee Rules

- First and last names must contain between 2 and 150 characters.
- Email addresses must contain between 2 and 255 characters and match the configured email pattern.
- Phone numbers must follow the supported Philippine mobile number format.
- Employee first-name and last-name combinations must be unique, ignoring case.
- Email addresses must be unique, ignoring case.
- Employee updates must provide at least one field.
- Employee numbers follow the `EMP-<year>-<number>` format.

### Department Rules

- Department names must contain between 2 and 255 characters.
- Department names must be unique, ignoring case.
- Descriptions, when provided, must contain between 10 and 355 characters.
- Department updates must provide at least one field.
- Department codes follow the `DEP-<first-three-letters>-<year>-<sequence>` format.

### Transfer and Deletion Rules

- Employee transfers require the employee and destination department to exist.
- Deleting a nonexistent employee or department results in a not-found exception.

## Service Reference

### EmployeeService

| Method                                           | Responsibility                                                                     |
| ------------------------------------------------ | ---------------------------------------------------------------------------------- |
| `getAllEmployees()`                              | Retrieves all employee records.                                                    |
| `getEmployees(FilterEmployeeInputDto)`           | Maps filter input and retrieves matching employees.                                |
| `getEmployeesByDepartment(String)`               | Retrieves employees assigned to a department.                                      |
| `getEmployeeById(String)`                        | Retrieves an employee by ID.                                                       |
| `registerEmployee(RegisterEmployeeInputDto)`     | Validates input, checks duplicates, generates identifiers, and saves the employee. |
| `updateEmployee(String, UpdateEmployeeInputDto)` | Partially updates an employee record.                                              |
| `transferDepartment(String, String)`             | Transfers an employee to an existing department.                                   |
| `deleteEmployeeById(String)`                     | Deletes an employee by ID.                                                         |
| `generateEmployeeNumber()`                       | Generates an employee number.                                                      |

### DepartmentService

| Method                                               | Responsibility                                                                            |
| ---------------------------------------------------- | ----------------------------------------------------------------------------------------- |
| `getAllDepartments()`                                | Retrieves all department records.                                                         |
| `getDepartments(FilterDepartmentInputDto)`           | Maps filter input and retrieves matching departments.                                     |
| `getDepartmentById(String)`                          | Retrieves a department by ID.                                                             |
| `registerDepartment(RegisterDepartmentInputDto)`     | Validates input, checks duplicate names, generates identifiers, and saves the department. |
| `updateDepartment(String, UpdateDepartmentInputDto)` | Partially updates a department record.                                                    |
| `deleteDepartmentById(String)`                       | Deletes a department by ID.                                                               |

Filtering and sorting are supported through filter DTOs, specifications, and sorting enums. The current CLI exposes the core CRUD and lookup operations.

## Testing

The project includes unit tests built with JUnit Jupiter and Mockito.

**Test classes:**

- `EmployeeServiceTest`
- `DepartmentServiceTest`

**Testing approach:**

- Mock repository dependencies to isolate service behavior.
- Inject a fixed `Clock` to make time-dependent operations deterministic.
- Test successful operations and expected exception scenarios.

**Covered scenarios include:**

- Retrieving and listing records.
- Not-found behavior.
- Successful registration.
- Duplicate detection.
- Validation failures.
- Partial updates.
- Department transfers.
- Successful deletion and missing-record behavior.
- Generated identifier formats.

Run the complete test suite:

```powershell
mvn test
```

## Design Decisions and Concepts

The project applies several object-oriented design and software architecture principles.

- **Single Responsibility Principle (SRP):** Separates console interaction, business operations, validation, mapping, and persistence into dedicated components.
- **Dependency Inversion Principle (DIP):** Services depend on repository interfaces rather than concrete file repository implementations.
- **Constructor Injection:** Dependencies are provided through constructors instead of being instantiated inside dependent classes.
- **Repository Abstraction:** Defines persistence contracts that allow storage implementations to change without rewriting business logic.
- **Manual Dependency Injection:** The application entry point acts as the composition root, constructing and wiring application dependencies.
- **DTO Separation:** Distinguishes raw console input from parsed, strongly typed application data.
- **Clock Injection:** Makes time-dependent operations easier to test with deterministic timestamps.
- **Specification Pattern:** Encapsulates reusable filtering conditions using Java predicates.
- **Sorting Abstraction:** Separates sorting behavior from service and repository responsibilities.
- **Custom Exceptions:** Represents expected application and domain errors explicitly.
- **Atomic File Replacement:** Uses temporary files and move operations to reduce the risk of partially written CSV files.

## Known Limitations

- CSV parsing currently uses simple comma splitting; commas inside field values are not escaped.
- Repository deletion operations remove records from the loaded map but do not rewrite the CSV file, so deletions may not persist after restarting the application.
- Employee registration currently stores the supplied department ID without verifying that the department exists. Department existence is checked during employee transfers.
- Filtering and sorting are supported in the service and repository layers but are not yet exposed through the CLI.
- File operations do not include locking or concurrency protection.
- Department code generation uses the first three characters of the department name. Names shorter than three characters can cause code generation to fail.
- Employee number generation combines an employee count with a random number, so the generated number may exceed four digits as the employee count increases.
- The project does not currently configure an executable fat JAR.
