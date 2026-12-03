# Bank Management System

A simple console-based bank application written in Java. It uses JDBC to store account data in a MySQL database, so accounts and balances are saved even after the program is closed.

## What it does

When you run the program, a menu appears:

```
===== BANK SYSTEM =====
1. Create Account
2. Deposit
3. Withdraw
4. Check Balance
0. Exit
```

- Create a new Savings or Current account with a starting balance
- Deposit money into an account
- Withdraw money from an account
- Check the account details and balance
- If you try to withdraw more than the balance, the program shows an error and the balance stays the same

Example of Check Balance:

```
Account No: 1003
Name      : Tharun
Type      : Savings
Balance   : Rs.1000.0
```

## Technologies used

- Java
- MySQL 8.0
- JDBC (MySQL Connector/J 9.7.0)

## Project files

- `BankManagementSystem.java` has the main program, the account classes, the database connection and the database code
- `setup.sql` creates the `bankdb` database and the `accounts` table
- `mysql-connector-j-9.7.0.jar` is the driver that lets Java talk to MySQL

Main classes inside the program:

- `Account`, `SavingsAccount`, `CurrentAccount` for the account types
- `DBConnection` for connecting to MySQL
- `AccountDAO` for all the SQL queries
- `InsufficientBalanceException` for the low balance error

## How to run it

**1. Install the requirements**

You need the JDK and MySQL Server 8.0 installed.

**2. Create the database**

Log in to MySQL and run the setup file:

```
mysql -u root -p
```

```sql
source path/to/setup.sql
```

**3. Set your MySQL password**

Open `BankManagementSystem.java`, find the `DBConnection` class, and change these lines to match your MySQL login:

```java
private static final String USER = "root";
private static final String PASS = "your_mysql_password";
```

**4. Compile**

On Windows:

```
javac -cp ".;mysql-connector-j-9.7.0.jar" BankManagementSystem.java
```

On Mac or Linux:

```
javac -cp ".:mysql-connector-j-9.7.0.jar" BankManagementSystem.java
```

**5. Run**

On Windows:

```
java -cp ".;mysql-connector-j-9.7.0.jar" BankManagementSystem
```

On Mac or Linux:

```
java -cp ".:mysql-connector-j-9.7.0.jar" BankManagementSystem
```

## Common problems

- **Access denied for user root**: the password in `DBConnection` does not match your MySQL password.
- **Can't connect to MySQL server on localhost:3306**: the MySQL service is not running. On Windows, start it with `net start MySQL80` in an Administrator PowerShell.
- **ClassNotFoundException for the MySQL driver**: the jar file is missing from the classpath. Run the commands from the folder that contains the jar.

## Note

Never upload your real database password to GitHub. Keep a placeholder in the code before you push.
