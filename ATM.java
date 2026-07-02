import java.util.HashMap;
import java.util.Map;

/**
 * Represents the ATM machine.
 * Holds a registry of bank accounts and exposes operations
 * (withdraw, deposit, checkBalance) that act on a logged-in account.
 */
public class ATM {

    private final Map<String, BankAccount> accounts;
    private BankAccount currentAccount;

    private static final double MAX_WITHDRAWAL_PER_TRANSACTION = 50000;

    public ATM() {
        accounts = new HashMap<>();
        seedDemoAccounts();
    }

    private void seedDemoAccounts() {
        accounts.put("1001", new BankAccount("1001", "Aarav Sharma", "1234", 5000));
        accounts.put("1002", new BankAccount("1002", "Priya Singh", "4321", 12500));
        accounts.put("1003", new BankAccount("1003", "Rohan Mehta", "0000", 750));
    }

    /**
     * Attempts to authenticate a user with account number + PIN.
     * Returns true on success and sets the current session account.
     */
    public boolean login(String accountNumber, String pin) {
        BankAccount account = accounts.get(accountNumber);
        if (account != null && account.validatePin(pin)) {
            currentAccount = account;
            return true;
        }
        return false;
    }

    public void logout() {
        currentAccount = null;
    }

    public boolean isLoggedIn() {
        return currentAccount != null;
    }

    public BankAccount getCurrentAccount() {
        return currentAccount;
    }

    /**
     * Result wrapper so the GUI can show a clear success/failure message.
     */
    public static class TransactionResult {
        public final boolean success;
        public final String message;

        public TransactionResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
    }

    public TransactionResult withdraw(double amount) {
        if (currentAccount == null) {
            return new TransactionResult(false, "No account is logged in.");
        }
        if (amount <= 0) {
            return new TransactionResult(false, "Enter a valid amount greater than zero.");
        }
        if (amount % 1 != 0) {
            return new TransactionResult(false, "Please withdraw in whole currency units.");
        }
        if (amount > MAX_WITHDRAWAL_PER_TRANSACTION) {
            return new TransactionResult(false,
                    "Cannot withdraw more than " + BankAccount.formatCurrency(MAX_WITHDRAWAL_PER_TRANSACTION)
                            + " in a single transaction.");
        }
        if (amount > currentAccount.getBalance()) {
            return new TransactionResult(false, "Insufficient balance. Available: "
                    + BankAccount.formatCurrency(currentAccount.getBalance()));
        }

        boolean ok = currentAccount.withdraw(amount);
        if (ok) {
            return new TransactionResult(true, "Withdrawal successful. Please collect your cash.");
        }
        return new TransactionResult(false, "Withdrawal failed. Please try again.");
    }

    public TransactionResult deposit(double amount) {
        if (currentAccount == null) {
            return new TransactionResult(false, "No account is logged in.");
        }
        if (amount <= 0) {
            return new TransactionResult(false, "Enter a valid amount greater than zero.");
        }

        boolean ok = currentAccount.deposit(amount);
        if (ok) {
            return new TransactionResult(true, "Deposit successful.");
        }
        return new TransactionResult(false, "Deposit failed. Please try again.");
    }

    public double checkBalance() {
        if (currentAccount == null) {
            return 0;
        }
        return currentAccount.getBalance();
    }
}