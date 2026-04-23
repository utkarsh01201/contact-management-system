# Contact Management System

A simple desktop app to manage your contacts built with Java Swing and MySQL.

## What it does

- Add new contacts (name, phone, email)
- Edit existing contacts
- Delete contacts
- Search contacts by name, phone or email

## Tech used

- Java (Swing for UI)
- MySQL (for storing data)
- JDBC (to connect Java with MySQL)

## How to run

**Step 1** - Make sure MySQL is installed and running

**Step 2** - Open MySQL and run the `database_setup.sql` file to create the database

**Step 3** - Open `ContactApp.java` and update your MySQL password on line 13:
```java
static final String PASS = "your_password";
```

**Step 4** - Put the `mysql-connector-j-*.jar` file in the same folder

**Step 5** - Run the `run.bat` file (on Windows)

Or manually compile and run:
```
javac -cp ".;mysql-connector-j-9.6.0.jar" ContactApp.java
java -cp ".;mysql-connector-j-9.6.0.jar" ContactApp
```

## Requirements

- Java 8 or above
- MySQL 8 or above
- MySQL Connector/J jar (download from mysql.com)

## Notes

- The jar file is not included in this repo, download it separately
- Make sure to run the SQL file before launching the app
