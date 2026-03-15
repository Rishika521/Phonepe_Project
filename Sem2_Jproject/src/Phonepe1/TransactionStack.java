package Phonepe1;

public class TransactionStack {

    private Transaction[] stack;
    private int top;
    private int capacity;

    // constructor
    public TransactionStack(int size) {
        capacity = size;
        stack = new Transaction[capacity];
        top = -1;
    }

    // Automatically resize when full
    private void resize() {
        capacity = capacity * 2;
        Transaction[] newStack = new Transaction[capacity];

        for (int i = 0; i <= top; i++) {
            newStack[i] = stack[i];
        }

        stack = newStack;

        System.out.println("Stack capacity increased to " + capacity);
    }

    // PUSH
    public void push(Transaction t) {

        if (top == capacity - 1) {
            resize(); // increase size automatically
        }

        stack[++top] = t;
    }

    // POP
    public Transaction pop() {

        if (top == -1) {
            System.out.println("Stack Underflow!");
            return null;
        }

        return stack[top--];
    }

    // PEEK
    public Transaction peek() {

        if (top == -1) {
            return null;
        }

        return stack[top];
    }

    // EMPTY CHECK
    public boolean isEmpty() {
        return top == -1;
    }

    // SIZE
    public int size() {
        return top + 1;
    }
}