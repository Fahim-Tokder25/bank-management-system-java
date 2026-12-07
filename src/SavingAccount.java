public class SavingAccount extends Account {
    public SavingAccount(int accountNumber, String name, int pin, double balance) {
        super(accountNumber, name, pin, balance);
    }

    @Override
    public String withdraw(double amount) {
        double minbalance = 500;
        if (amount <= 0) {
            return "Invalid amount";
        }
        if (getBalance() - amount < minbalance) {
            return "Withdrawal denied. Minimum balance of 500 must be maintained";
        }
        setBalance(getBalance() - amount);
        return "Withdrawal Successful.\n" + "Remaining Balance: " + getBalance();
    }

    @Override
    public String getAccountType() {
        return "Savings Account";
    }
}
