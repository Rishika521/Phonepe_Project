package Phonepe1;

import java.util.*;

public class PhonePeSystem {

    // HashMap for fast lookup
    private Map<String, User> userMap = new HashMap<>();

    // Stack for undo
    private TransactionStack undoStack = new TransactionStack(100);

    // Queue for transfer processing
    private Queue<Transaction> transferQueue = new LinkedList<>();

    // ---------------- VALIDATION ----------------

    public boolean isValidMobile(String mobile) {
        return mobile.matches("\\d{10}");
    }

    public boolean isValidDOB(String dob) {
        return dob.matches("\\d{2}-\\d{2}-\\d{4}");
    }

    // ---------------- ADD USER ----------------

    public void addUser(String mobile, String name, String dob, double balance) {

        if (!isValidMobile(mobile)) {
            System.out.println("Invalid Mobile");
            return;
        }

        if (!isValidDOB(dob)) {
            System.out.println("Invalid DOB format");
            return;
        }

        if (userMap.containsKey(mobile)) {
            System.out.println("User already exists");
            return;
        }

        userMap.put(mobile, new User(mobile, name, dob, balance));

        System.out.println("User Added Successfully");
    }

    // ---------------- SEARCH USER ----------------

    public void searchUser(String mobile) {

        User u = userMap.get(mobile);

        if (u == null) {
            System.out.println("User Not Found");
            return;
        }

        System.out.println("\nUser Profile");
        System.out.println("Name : " + u.name);
        System.out.println("Mobile : " + u.mobile);
        System.out.println("Balance : ₹" + u.balance);
        System.out.println("Transactions : " + u.transactionCount);
    }

    // ---------------- ADD MONEY ----------------

    public void addMoney(String mobile, double amount) {

        User u = userMap.get(mobile);

        if (u == null) {
            System.out.println("User not found");
            return;
        }

        u.balance += amount;
        u.transactionCount++;

        u.history.add("Added ₹" + amount + " | New Balance: ₹" + u.balance);

        undoStack.push(new Transaction("ADD", null, mobile, amount));

        System.out.println("Money Added");
    }

    // ---------------- TRANSFER REQUEST ----------------

    public void requestTransfer(String from, String to, double amount) {

        Transaction t = new Transaction("TRANSFER", from, to, amount);

        transferQueue.add(t);   // still demonstrates Queue DS

        processTransfers();     // process immediately
    }
    // ---------------- PROCESS QUEUE ----------------

    public void processTransfers() {

        while (!transferQueue.isEmpty()) {

            Transaction t = transferQueue.poll();

            User sender = userMap.get(t.from);
            User receiver = userMap.get(t.to);

            if (sender == null || sender.balance < t.amount) {
                System.out.println("Transfer Failed");
                continue;
            }

            if (receiver == null) {

                Scanner sc = new Scanner(System.in);

                System.out.print("Receiver not found. Enter name for new user: ");
                String newName = sc.next();

                receiver = new User(t.to, newName, "01-01-2000", 0);
                userMap.put(t.to, receiver);

                System.out.println("New user created for receiver: " + newName);
            }

            sender.balance -= t.amount;
            receiver.balance += t.amount;

            sender.transactionCount++;
            receiver.transactionCount++;

            sender.history.add("Sent ₹" + t.amount + " to " + receiver.name +
                    " (" + receiver.mobile + ") | Balance Left: ₹" + sender.balance);

            receiver.history.add("Received ₹" + t.amount + " from " + sender.name +
                    " (" + sender.mobile + ") | Balance: ₹" + receiver.balance);

            undoStack.push(t);

            // Improved output
            System.out.println("\nTransfer Successful");
            System.out.println("Sender Balance: ₹" + sender.balance);
            System.out.println("Receiver Balance: ₹" + receiver.balance);
        }
    }

    // ---------------- UNDO ----------------

    public void undo() {

        if (undoStack.isEmpty()) {
            System.out.println("Nothing to Undo");
            return;
        }

        Transaction t = undoStack.pop();

        if (t.type.equals("TRANSFER")) {

            User sender = userMap.get(t.from);
            User receiver = userMap.get(t.to);

            sender.balance += t.amount;
            receiver.balance -= t.amount;

            sender.transactionCount--;
            receiver.transactionCount--;
        }

        System.out.println("Last Transaction Undone");
    }

    // ---------------- HISTORY ----------------

    public void showHistory(String mobile) {

        User u = userMap.get(mobile);

        if (u == null) {
            System.out.println("User not found");
            return;
        }

        System.out.println("\n====== TRANSACTION HISTORY ======");
        System.out.println("User: " + u.name + " (" + u.mobile + ")");
        System.out.println("---------------------------------");

        if (u.history.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }

        for (String h : u.history) {
            System.out.println(h);
        }
    }

    // ---------------- LOW BALANCE ----------------

    public void lowBalanceUsers() {

        boolean found = false;

        for (User u : userMap.values()) {

            if (u.balance < 500) {
                System.out.println(u.name + " : ₹" + u.balance);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No user found with low balance.");
        }
    }
    // ---------------- PRIORITY QUEUE (VIP USERS) ----------------

    public void showVIPUsers() {

        PriorityQueue<User> pq =
                new PriorityQueue<>((a, b) -> Double.compare(b.balance, a.balance));

        pq.addAll(userMap.values());

        System.out.println("\nTop Wallet Users");

        int rank = 1;

        while (!pq.isEmpty() && rank <= 5) {

            User u = pq.poll();

            System.out.println(rank + ". " + u.name + " - ₹" + u.balance);

            rank++;
        }
    }

    // ---------------- BALANCE REPORT (SORTING) ----------------

    public void balanceReport() {

        User[] arr = userMap.values().toArray(new User[0]);

        int n = arr.length;

        // Bubble Sort
        for (int i = 0; i < n - 1; i++) {

            for (int j = 0; j < n - i - 1; j++) {

                if (arr[j].balance < arr[j + 1].balance) {

                    User temp = arr[j];
                    arr[j] = arr[j + 1];
                    arr[j + 1] = temp;
                }
            }
        }

        System.out.println("\n========== BALANCE REPORT ==========");
        System.out.println("Mobile        Name        Balance");
        System.out.println("------------------------------------");

        for (User u : arr) {
            System.out.printf("%-13s %-10s ₹%.2f%n",
                    u.mobile, u.name, u.balance);
        }
        }
    public void systemStats() {

        int totalUsers = userMap.size();
        int totalTransactions = 0;
        double totalBalance = 0;

        for(User u : userMap.values()) {
            totalTransactions += u.transactionCount;
            totalBalance += u.balance;
        }

        System.out.println("\n===== SYSTEM STATS =====");
        System.out.println("Total Users: " + totalUsers);
        System.out.println("Total Transactions: " + totalTransactions);
        System.out.println("Total Money in Wallets: ₹" + totalBalance);
    }

    // ---------------- MAIN ----------------

    public static void main(String[] args) {

        PhonePeSystem system = new PhonePeSystem();

        Scanner sc = new Scanner(System.in);

        while (true) {

        	System.out.println("\n====== PHONEPE WALLET MENU ======");
        	System.out.println("1. Add User        2. Transfer Money");
        	System.out.println("3. Add Money       4. Search User");
        	System.out.println("5. History         6. Undo");
        	System.out.println("7. Low Balance     8. VIP Users");
        	System.out.println("9. Balance Report  10. System Statistics");
        	System.out.println("11. Exit");
        	System.out.println("Enter your choice:");
        	int choice = sc.nextInt();

            switch (choice) {

                case 1:
                    System.out.print("Mobile: ");
                    String m = sc.next();
                    System.out.print("Name: ");
                    String n = sc.next();
                    System.out.print("DOB: ");
                    String d = sc.next();
                    System.out.print("Balance: ");
                    double b = sc.nextDouble();

                    system.addUser(m, n, d, b);
                    break;

                case 2:
                    System.out.print("From: ");
                    String f = sc.next();
                    System.out.print("To: ");
                    String t = sc.next();
                    System.out.print("Amount: ");
                    double a = sc.nextDouble();

                    system.requestTransfer(f, t, a);
                    break;


                case 3:
                    System.out.print("Mobile: ");
                    String mob = sc.next();
                    System.out.print("Amount: ");
                    double amt = sc.nextDouble();

                    system.addMoney(mob, amt);
                    break;

                case 4:
                    System.out.print("Mobile: ");
                    system.searchUser(sc.next());
                    break;

                case 5:
                    System.out.print("Mobile: ");
                    system.showHistory(sc.next());
                    break;

                case 6:
                    system.undo();
                    break;

                case 7:
                    system.lowBalanceUsers();
                    break;

                case 8:
                    system.showVIPUsers();
                    break;

                case 9:
                    system.balanceReport();
                    break;
                case 10:
                    system.systemStats();
                    break;
                case 11:
                    System.exit(0);
            }
        }
    }
}