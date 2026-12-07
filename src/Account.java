public abstract class Account {
    private int accountNumber;
    private String name;
    private int pin;
    private double balance;

    public Account(int accountNumber, String name, int pin, double balance) {
        this.accountNumber = accountNumber;
        this.name = name;
        this.pin = pin;
        this.balance = balance;
    }

    public int getAccountNumber() {
        return accountNumber;
    }

    public String getName() {
        return name;
    }

    public int getPin() {
        return pin;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public void deposite(double amount) {
        if (amount > 0) {
            balance += amount;
        }
    }

    public abstract String withdraw(double amount);

    public abstract String getAccountType();

    public String Details() {
        return "Account Number: " + accountNumber +
                " | Name: " + name +
                " | Account Type: " + getAccountType() +
                " | Balance: " + balance;
    }
}
