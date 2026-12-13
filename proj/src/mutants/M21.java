package mutants;

public class M21 {
    private M21() {
    }
   
    class Account {
        private String accountNumber;
        private double balance;
        private String status; // "Verified", "Suspended", "Closed"

        public Account(String accountNumber, double initialBalance, String initialStatus) {
            this.accountNumber = accountNumber;
            this.balance = initialBalance;
            this.status = initialStatus;
        }

        public boolean deposit(double amount) {
            if (status.equals("Closed") || amount <= 0) {
                return false;
            }
            balance += amount;
            return true;
        }

        public boolean withdraw(double amount) {
            if (status.equals("Closed") || status.equals("Suspended") || amount <= 0) {
                return false;
            }
            if (amount > balance) {
                return false;
            }
            balance -= amount;
            return true;
        }

        public boolean transfer(Account targetAccount, double amount, double transferLimit) {
            if (status.equals("Closed") || status.equals("Suspended")) {
                return false;
            }
            if (amount <= 0 || amount > transferLimit || amount > balance) {
                return false;
            }
            if (targetAccount == null || targetAccount.getStatus().equals("Closed")) {
                return false;
            }
            
            this.balance -= amount;
            targetAccount.deposit(amount);
            return true;
        }

        public void updateStatus(String trigger) {
            switch (trigger) {
                case "Verify":
                    if (this.status.equals("Unverified")) this.status = "Verified";
                    break;
                case "Violation":
                    if (this.status.equals("Verified")) this.status = "Suspended";
                    break;
                case "AdminAction":
                    this.status = "Closed";
                    break;
                case "Appeal":
                    if (this.status.equals("Suspended")) this.status = "Verified";
                    break;
                default:
                    // No change for invalid triggers
                    break;
            }
        }

        public double getBalance() {
            return balance;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getAccountNumber() {
            return accountNumber;
        }
    }


    class TransactionProcessor {
        public static boolean validateTransactionMetrics(double amount, double balance, String status, int creditScore) {
            // Complex decision path for white-box testing and control flow graphs
            if (status.equals("Closed")) {
                return false;
            }
            if (amount <= 0) {
                return false;
            }
            if (status.equals("Suspended") && amount > 100.0) {
                return false;
            }
            if (creditScore < 600 && amount >= 500.0) {
                return false;
            }
            return true;
        }
    }



}
