# MedCore

MedCore is a Java Swing OOP project for managing patients, doctors, medicines,
appointments, and prescriptions.

## Run from VS Code

1. Install Java JDK 8 or newer.
2. Install MySQL and import `medcore.sql`.
3. Open this folder in VS Code.
4. Install the VS Code Extension Pack for Java if it is not already installed.
5. Run:

```bash
mvn clean compile exec:java
```

Default login:

```text
Username: user
Password: user123
```

## Database Settings

The app reads these optional environment variables:

```text
MEDCORE_DB_URL
MEDCORE_DB_USER
MEDCORE_DB_PASSWORD
```

Defaults:

```text
jdbc:mysql://localhost:3306/medcore
root
2003
```
