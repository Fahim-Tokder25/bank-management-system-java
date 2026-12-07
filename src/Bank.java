public class Bank {
    private Account[] ac = new Account[100];
    private int count = 0;

    public String createAccount(Account account) {
        if (count >= ac.length) {
            return "Bank Storage id full";
        }
        if (find(account.getAccountNumber()) != null) {
            return "Account number already exists";
        }
        if (account.getBalance() < 500) {
            return "Initial Balance must be at least 500.";
        }
        ac[count] = account;
        count++;
        return "Account created successfully";
    }

    public Account find(int number) {
        for (int i = 0; i < count; i++) {
            if (ac[i].getAccountNumber() == number) {
                return ac[i];
            }
        }
        return null;
    }

    public String deposit(int number, int pin, double amount) {
        Account account = find(number);
        if (account == null) {
            return "Account not found";
        }
        if (account.getPin() != pin) {
            return "Wrong pin";
        }
        if (amount <= 0) {
            return "Invalid deposit amount";
        }
        account.deposite(amount);
        return "Deposit successful.\n" + "Current Balance: " + account.getBalance();
    }

    public String withdraw(int number, int pin, double amount) {
        Account account = find(number);
        if (account == null) {
            return "Account not found";
        }
        if (account.getPin() != pin) {
            return "Wrong pin";
        }
        return account.withdraw(amount);
    }

    public String balance(int num, int pin) {
        Account account = find(num);
        if (account == null) {
            return "Account not found";
        }
        if (account.getPin() != pin) {
            return "Wrong PIN";
        }
        return "Current Balance: " + account.getBalance();
    }

    public String details(int number, int pin) {
        Account account = find(number);
        if (account == null) {
            return "Account not found.";
        }
        if (account.getPin() != pin) {
            return "Wrong PIN";
        }
        return account.Details();
    }
}
