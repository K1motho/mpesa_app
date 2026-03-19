import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * A simple M-Pesa-like transaction system demonstrating LinkedList and HashSet.
 */
public class MpesaSystem {
    private static final Scanner scanner = new Scanner(System.in);
    private static final Map<String, User> users = new HashMap<>();          // phone -> User
    private static final Set<String> registeredPhones = new HashSet<>();    // explicit set of phones
    private static final Set<String> transactionIds = new HashSet<>();      // ensure unique transaction IDs
    private static final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void main(String[] args) {
        System.out.println("======================================");
        System.out.println("   Welcome to M-Pesa Lite System");
        System.out.println("======================================");

        boolean exit = false;
        while (!exit) {
            System.out.println("\n--- Main Menu ---");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Choose option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> register();
                case "2" -> login();
                case "3" -> {
                    System.out.println("Thank you for using M-Pesa Lite. Goodbye!");
                    exit = true;
                }
                default -> System.out.println("Invalid option. Please try again.");
            }
        }
    }

    /** Register a new user */
    private static void register() {
        System.out.print("Enter your full name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Enter your phone number (e.g., 254712345678): ");
        String phone = scanner.nextLine().trim();

        if (registeredPhones.contains(phone)) {
            System.out.println("Phone number already registered.");
            return;
        }

        System.out.print("Set a 4-digit PIN: ");
        String pin = scanner.nextLine().trim();
        if (pin.length() != 4 || !pin.matches("\\d+")) {
            System.out.println("PIN must be exactly 4 digits.");
            return;
        }

        User newUser = new User(name, phone, pin);
        users.put(phone, newUser);
        registeredPhones.add(phone);
        System.out.println("Registration successful! You can now log in.");
    }

    /** Login existing user */
    private static void login() {
        System.out.print("Enter phone number: ");
        String phone = scanner.nextLine().trim();
        System.out.print("Enter PIN: ");
        String pin = scanner.nextLine().trim();

        User user = users.get(phone);
        if (user == null || !user.getPin().equals(pin)) {
            System.out.println("Invalid phone number or PIN.");
            return;
        }

        System.out.println("\nLogin successful! Welcome, " + user.getName() + ".");
        userMenu(user);
    }

    /** Logged-in user menu */
    private static void userMenu(User user) {
        boolean logout = false;
        while (!logout) {
            System.out.println("\n--- " + user.getName() + " ---");
            System.out.println("1. Check Balance");
            System.out.println("2. Send Money");
            System.out.println("3. Withdraw Cash");
            System.out.println("4. Deposit Money");
            System.out.println("5. View Transaction History");
            System.out.println("6. Logout");
            System.out.print("Choose option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> checkBalance(user);
                case "2" -> sendMoney(user);
                case "3" -> withdraw(user);
                case "4" -> deposit(user);
                case "5" -> viewTransactions(user);
                case "6" -> {
                    System.out.println("Logging out...");
                    logout = true;
                }
                default -> System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private static void checkBalance(User user) {
        System.out.printf("Your current balance is KES %.2f%n", user.getBalance());
    }

    private static void sendMoney(User sender) {
        System.out.print("Enter recipient's phone number: ");
        String receiverPhone = scanner.nextLine().trim();
        User receiver = users.get(receiverPhone);
        if (receiver == null) {
            System.out.println("Recipient not found.");
            return;
        }

        System.out.print("Enter amount to send (KES): ");
        double amount;
        try {
            amount = Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid amount.");
            return;
        }

        if (amount <= 0) {
            System.out.println("Amount must be positive.");
            return;
        }
        if (sender.getBalance() < amount) {
            System.out.println("Insufficient balance.");
            return;
        }

        // Perform transfer
        sender.setBalance(sender.getBalance() - amount);
        receiver.setBalance(receiver.getBalance() + amount);

        // Create transaction records
        String transactionId = generateUniqueId();
        String timestamp = LocalDateTime.now().format(dtf);

        Transaction senderTxn = new Transaction(
                transactionId,
                "SEND",
                amount,
                "To: " + receiver.getPhone(),
                timestamp
        );
        sender.addTransaction(senderTxn);

        Transaction receiverTxn = new Transaction(
                generateUniqueId(),  // separate ID for receiver's record
                "RECEIVE",
                amount,
                "From: " + sender.getPhone(),
                timestamp
        );
        receiver.addTransaction(receiverTxn);

        System.out.printf("Successfully sent KES %.2f to %s%n", amount, receiver.getName());
    }

    private static void withdraw(User user) {
        System.out.print("Enter amount to withdraw (KES): ");
        double amount;
        try {
            amount = Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid amount.");
            return;
        }

        if (amount <= 0) {
            System.out.println("Amount must be positive.");
            return;
        }
        if (user.getBalance() < amount) {
            System.out.println("Insufficient balance.");
            return;
        }

        user.setBalance(user.getBalance() - amount);
        String transactionId = generateUniqueId();
        String timestamp = LocalDateTime.now().format(dtf);
        Transaction txn = new Transaction(
                transactionId,
                "WITHDRAW",
                amount,
                "Cash withdrawal",
                timestamp
        );
        user.addTransaction(txn);

        System.out.printf("Withdrawal of KES %.2f successful. New balance: KES %.2f%n", amount, user.getBalance());
    }

    private static void deposit(User user) {
        System.out.print("Enter amount to deposit (KES): ");
        double amount;
        try {
            amount = Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid amount.");
            return;
        }

        if (amount <= 0) {
            System.out.println("Amount must be positive.");
            return;
        }

        user.setBalance(user.getBalance() + amount);
        String transactionId = generateUniqueId();
        String timestamp = LocalDateTime.now().format(dtf);
        Transaction txn = new Transaction(
                transactionId,
                "DEPOSIT",
                amount,
                "Cash deposit",
                timestamp
        );
        user.addTransaction(txn);

        System.out.printf("Deposit of KES %.2f successful. New balance: KES %.2f%n", amount, user.getBalance());
    }

    private static void viewTransactions(User user) {
        LinkedList<Transaction> history = user.getTransactions();
        if (history.isEmpty()) {
            System.out.println("No transactions yet.");
        } else {
            System.out.println("\n--- Transaction History ---");
            for (Transaction txn : history) {
                System.out.println(txn);
            }
        }
    }

    /** Generate a unique transaction ID using a Set to avoid duplicates */
    private static String generateUniqueId() {
        String id;
        do {
            id = "TXN" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (transactionIds.contains(id));
        transactionIds.add(id);
        return id;
    }
}

/** Represents a user of the system */
class User {
    private final String name;
    private final String phone;
    private final String pin;
    private double balance;
    private final LinkedList<Transaction> transactions;  // LinkedList used here

    public User(String name, String phone, String pin) {
        this.name = name;
        this.phone = phone;
        this.pin = pin;
        this.balance = 0.0;
        this.transactions = new LinkedList<>();
    }

    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getPin() { return pin; }
    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }
    public LinkedList<Transaction> getTransactions() { return transactions; }

    public void addTransaction(Transaction txn) {
        transactions.add(txn);  // add to end of list (chronological order)
    }
}

/** Represents a single transaction */
class Transaction {
    private final String id;
    private final String type;
    private final double amount;
    private final String description;
    private final String timestamp;

    public Transaction(String id, String type, double amount, String description, String timestamp) {
        this.id = id;
        this.type = type;
        this.amount = amount;
        this.description = description;
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | %s | KES %.2f | %s", id, timestamp, type, amount, description);
    }
}