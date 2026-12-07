public class CurrentAccount extends Account {
    private double overdraftLimit = 5000;

    public CurrentAccount(int accountNumber, String name, int pin, double balance) {
        super(accountNumber, name, pin, balance);
    }

    @Override
    public String withdraw(double amount) {
        double minabalance = 1000;
        if (amount <= 0) {
            return "Invalid Withdrawal amount";
        }
        if (getBalance() - amount < 1000) {
            return "Withdrawal denied. Minimum balance of 1000 must be maintained";
        }
        setBalance(getBalance() - amount);
        return "Withdrawal Successful.\n" + "Remaining Balance: " + getBalance();
    }

    @Override
    public String getAccountType() {
        return "Current Account";
    }
}
