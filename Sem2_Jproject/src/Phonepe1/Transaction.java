package Phonepe1;

import java.util.UUID;

public class Transaction {

    public String transactionId;
    public String type;
    public String from;
    public String to;
    public double amount;

    public Transaction(String type, String from, String to, double amount) {

        this.transactionId = UUID.randomUUID().toString().substring(0,8);
        this.type = type;
        this.from = from;
        this.to = to;
        this.amount = amount;
    }
}