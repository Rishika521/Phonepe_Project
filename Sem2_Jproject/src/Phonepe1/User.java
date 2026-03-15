package Phonepe1;

import java.util.ArrayList;
import java.util.List;

public class User {

    public String mobile;
    public String name;
    public String dob;
    public double balance;

    public int transactionCount;

    // ArrayList for transaction history
    public List<String> history;

    public User(String mobile, String name, String dob, double balance) {
        this.mobile = mobile;
        this.name = name;
        this.dob = dob;
        this.balance = balance;
        this.transactionCount = 0;
        this.history = new ArrayList<>();
    }
}