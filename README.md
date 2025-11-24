# LogisTech – Warehouse Orchestration System

## Project Overview

LogisTech is a Java + MySQL based warehouse simulation system that models how a real logistics warehouse handles incoming packages, assigns them to storage bins, and prepares shipments for trucks.

Packages enter the system, get processed in order, are allocated to the most suitable storage bins, and every action is recorded in the database so the flow can always be traced and verified.



---

## What the System Actually Does

In simple terms:
- Packages arrive one by one
- They are placed in a waiting line (queue)
- The system finds the best storage bin for each package
- Every movement is stored in MySQL
- Selected packages are later prepared for truck loading

It simulates the decision-making logic of a warehouse instead of just printing random outputs.

---

## Core Concepts Used

- Singleton Pattern – Only one controller manages the warehouse
- Queue (FIFO) – Packages are processed in the order they arrive
- Binary Search – Efficiently finds the best-fit storage bin
- Stack (LIFO) – Simulates truck loading and unloading
- JDBC + MySQL – Persistent storage for tracking
- Environment Variables – Secure handling of credentials

---

## Technologies & Tools

- Programming Language: Java
- JDK Version: 17+
- Database: MySQL
- Build Tool: Maven
- IDE: IntelliJ IDEA
- JDBC: MySQL Connector/J
- Config Management: .env + IntelliJ Environment Variables

---

## Database Structure

### bins
Stores the warehouse storage bins and their usage status.
- bin_id
- capacity
- used_space
- location_code

### shipment_logs
Stores the movement history of every package.
- id
- tracking_id
- bin_id
- status
- timestamp

---

## Environment Setup (.env)

To keep sensitive information secure, database credentials are not hardcoded.

Create a file named `.env` in the root directory:
```
DB_URL=jdbc:mysql://localhost:3306/logistech
DB_USER=root
DB_PASSWORD=your_mysql_password
```

The Database class reads these values like this:
```java
String url = System.getenv("DB_URL");
String user = System.getenv("DB_USER");
String password = System.getenv("DB_PASSWORD");
```

This approach keeps the project safe for GitHub and aligns with real backend practices.

---

## How To Run The Project

### Step 1: Create Database
Open MySQL Workbench and run:
```
CREATE DATABASE logistech;
USE logistech;
```

Then execute the provided schema file:
```
SOURCE database/schema.sql;
```

### Step 2: Configure Environment Variables

- Use the `.env` file as shown above

### Step 3: Build the Project
From project root:
```
mvn clean install
```

### Step 4: Run the Application

Using IntelliJ:
Click ▶ Run

OR using terminal:
```
mvn exec:java -Dexec.mainClass="logistech.Main"
```

---

## Sample Output
```
Starting LogisTech...
Package received: PKG-001
Package received: PKG-002
Assigned PKG-001 to Bin A-1
Assigned PKG-002 to Bin A-2
System execution completed successfully
```

---

## Git Ignore Configuration

Add the following into your `.gitignore` file:
```
# IntelliJ
.idea/
*.iml

# Maven
/target/

# Environment\ .env
.env

# OS files
.DS_Store

# Logs
*.log
```

This ensures sensitive data and build files are not pushed to GitHub.

---

## Project Structure (Simplified)
```
logistech
├── src/main/java/logistech
├── database/
├── .env
├── .gitignore
├── pom.xml
└── README.md
```

---

## Design Notes

The project is written with clarity in mind. Each class has a defined responsibility and focuses on logic that mirrors actual warehouse behaviour. Error handling is implemented to keep the application stable during database failures.

---



## Author
Created by: Rajat Kumar
Project: LogisTech – Warehouse Orchestration System

