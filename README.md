# Human Resource Information System (HRIS)

## 1. Project Overview

The **Human Resource Information System (HRIS)** is a Java-based application intended for CSCC20 class of 2026-2027, demonstrating encapsulation, abstraction, inheritance, and polymorphism.

The application provides centralized personnel management, including adding, updating, deleting, and viewing employee records.

## 2. Technologies Used

| Technology | Purpose |
|---|---|
| Java | Primary programming language |
| Java AWT | Graphical user interface |
| SQLite | Relational database |
| JDBC | Database operations |
| JavaDoc | API documentation |

## 3. Project Structure

```text
models/     Person and Personnel classes
dao/        Database CRUD operations
database/   SQLite connection and initialization
ui/         AWT graphical interface
src/app/    Application entry point
```

## 4. Getting Started

Open PowerShell in the project root directory, then compile the project:

```powershell
New-Item -ItemType Directory -Force -Path bin
& "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot\bin\javac.exe" `
  -cp "lib\sqlite-jdbc-3.54.1.0.jar" `
  -d bin `
  -sourcepath . `
  (Get-ChildItem models,database,dao,services,ui,src -Recurse -Filter *.java).FullName
```

Run the application:

```powershell
& "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot\bin\java.exe" `
  --enable-native-access=ALL-UNNAMED `
  -cp "bin;lib\*" `
  app.Main
```

On Windows, Java classpath entries are separated with a semicolon (`;`). Do not use Unix-style `:` separators or `\` line-continuation characters in PowerShell; the commands above use PowerShell backticks (`` ` ``) for line continuation.
