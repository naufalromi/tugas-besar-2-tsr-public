## Prerequisites

To run and build this project, ensure you have:
- **Java Development Kit (JDK) 21** (Required as per the `pom.xml` configuration)
- **Apache Maven** (for dependency management and build execution)
- **IntelliJ IDEA**

## Dependencies

This project relies on the following libraries, which are automatically downloaded and managed by Maven:

**Core Application:**
- **[JavaFX 21.0.2](https://openjfx.io/)** (`javafx-controls`, `javafx-fxml`) - For the graphical user interface.
- **[Gson 2.14.0](https://github.com/google/gson)** - Used for handling JSON serialization and deserialization. *(Note: The project standardizes on version 2.14.0)*.

**Testing Environment:**
- **[JUnit Jupiter 5.10.2](https://junit.org/junit5/)**
- **[AssertJ Core 3.27.7](https://assertj.github.io/doc/)**
- **[TestFX 4.0.18](https://github.com/TestFX/TestFX)**
- **[OpenJFX Monocle 21.0.2](https://github.com/TestFX/Monocle)**
## How to Run the Project

Because the project is configured with the `javafx-maven-plugin`, you can easily run the application directly from your terminal. No need to manually download or link the JavaFX SDK paths.

1. Open terminal and navigate to the root project (where the `pom.xml` is located).
2. Execute this command:
```bash
   mvn clean javafx:run
```

## How to Run Tests

To execute the unit tests, run:
```bash
mvn clean test
```

## How to Build the Project

To compile the application and package it, run:
```bash
mvn clean package
```
The compiled files will be generated inside the target/ directory.