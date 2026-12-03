import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class BankManagementSystem {

    public static void main(String[] args) {
        AccountDAO dao = new AccountDAO();
        Scanner sc = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\n===== BANK SYSTEM =====");
            System.out.println("1. Create Account");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Check Balance");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();

            try {
                if (choice == 1) {
                    sc.nextLine();
                    System.out.print("Enter name: ");
                    String name = sc.nextLine();
                    System.out.print("Type (1 = Savings, 2 = Current): ");
                    int type = sc.nextInt();
                    System.out.print("Opening balance: ");
                    double balance = sc.nextDouble();

                    int accNo = dao.createAccount(name, type == 1 ? "Savings" : "Current", balance);
                    System.out.println("Account created. Your account number is " + accNo);

                } else if (choice >= 2 && choice <= 4) {
                    System.out.print("Enter account number: ");
                    Account acc = dao.findAccount(sc.nextInt());

                    if (acc == null) {
                        System.out.println("Account not found.");
                    } else if (choice == 2) {
                        System.out.print("Amount to deposit: ");
                        acc.deposit(sc.nextDouble());
                        dao.updateBalance(acc.getAccountNumber(), acc.getBalance());   // save to DB
                    } else if (choice == 3) {
                        System.out.print("Amount to withdraw: ");
                        try {
                            acc.withdraw(sc.nextDouble());
                            dao.updateBalance(acc.getAccountNumber(), acc.getBalance()); // save to DB
                        } catch (InsufficientBalanceException e) {
                            System.out.println("Error: " + e.getMessage());
                        }
                    } else {
                        acc.showDetails();
                    }

                } else if (choice != 0) {
                    System.out.println("Invalid choice.");
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        } while (choice != 0);

        System.out.println("Thank you!");
        sc.close();
    }
}

// ---------- JDBC part ----------

// Gives out a connection to the database
class DBConnection {
    private static final String URL  = "jdbc:mysql://localhost:3306/bankdb";
    private static final String USER = "root";           // change to your MySQL username
    private static final String PASS = "NewPass123";  // change to your MySQL password

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}

// All SQL lives here (DAO = Data Access Object)
class AccountDAO {

    // INSERT a new row and return the auto-generated account number
    public int createAccount(String name, String type, double balance) throws SQLException {
        String sql = "INSERT INTO accounts (name, type, balance) VALUES (?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, type);
            ps.setDouble(3, balance);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    // SELECT a row and turn it into the right Account object (or null if not found)
    public Account findAccount(int accNo) throws SQLException {
        String sql = "SELECT name, type, balance FROM accounts WHERE acc_no = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, accNo);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                String name = rs.getString("name");
                String type = rs.getString("type");
                double balance = rs.getDouble("balance");

                if (type.equals("Savings")) {
                    return new SavingsAccount(accNo, name, balance);
                }
                return new CurrentAccount(accNo, name, balance);
            }
        }
    }

    // UPDATE the balance after a deposit or withdrawal
    public void updateBalance(int accNo, double newBalance) throws SQLException {
        String sql = "UPDATE accounts SET balance = ? WHERE acc_no = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDouble(1, newBalance);
            ps.setInt(2, accNo);
            ps.executeUpdate();
        }
    }
}

// ---------- Your original classes (only two getters added to Account) ----------

class InsufficientBalanceException extends Exception {
    public InsufficientBalanceException(String message) {
        super(message);
    }
}

class Account {
    private int accountNumber;
    private String name;
    private double balance;

    public Account(int accountNumber, String name, double balance) {
        this.accountNumber = accountNumber;
        this.name = name;
        this.balance = balance;
    }

    public int getAccountNumber() {      // NEW
        return accountNumber;
    }

    public double getBalance() {         // NEW
        return balance;
    }

    public double getMinimumBalance() {
        return 0;
    }

    public String getType() {
        return "Account";
    }

    public void deposit(double amount) {
        balance = balance + amount;
        System.out.println("Deposited. New balance: Rs." + balance);
    }

    public void withdraw(double amount) throws InsufficientBalanceException {
        if (balance - amount < getMinimumBalance()) {
            throw new InsufficientBalanceException(
                "Not enough balance. Minimum balance is Rs." + getMinimumBalance());
        }
        balance = balance - amount;
        System.out.println("Withdrawn. New balance: Rs." + balance);
    }

    public void showDetails() {
        System.out.println("Account No: " + accountNumber);
        System.out.println("Name      : " + name);
        System.out.println("Type      : " + getType());
        System.out.println("Balance   : Rs." + balance);
    }
}

class SavingsAccount extends Account {
    public SavingsAccount(int accNo, String name, double balance) {
        super(accNo, name, balance);
    }

    public double getMinimumBalance() {
        return 500;
    }

    public String getType() {
        return "Savings";
    }
}

class CurrentAccount extends Account {
    public CurrentAccount(int accNo, String name, double balance) {
        super(accNo, name, balance);
    }

    public String getType() {
        return "Current";
    }
}
