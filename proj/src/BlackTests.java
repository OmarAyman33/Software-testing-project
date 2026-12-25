import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;


public class BlackTests {

    private static final double delta = 0.001;
    private static final String failMsg =
            "Transfer failed: Check status, balance, or transfer limit ($1000.0)";

    // deposit ep

    // bb01 epD1 negative deposit fails
    @Test
    public void negativeDeposit() {
        Account acc = new Account("a1001", 1000.0, "Verified");
        assertEquals(false, acc.deposit(-100));
        assertEquals(1000.0, acc.getBalance(), delta);
    }

    // epD2 zero deposit fails
    @Test
    public void zeroDeposit() {
        Account acc = new Account("a1001", 1000.0, "Verified");
        assertEquals(false, acc.deposit(0));
        assertEquals(1000.0, acc.getBalance(), delta);
    }

    // epD3 valid deposit
    @Test
    public void validDeposit() {
        Account acc = new Account("a1001", 1000.0, "Verified");
        assertEquals(true, acc.deposit(250));
        assertEquals(1250.0, acc.getBalance(), delta);
    }

    // epD4 suspended blocks deposit
    @Test
    public void depositSuspended() {
        Account acc = new Account("a1001", 1000.0, "Suspended");
        assertEquals(false, acc.deposit(100));
        assertEquals(1000.0, acc.getBalance(), delta);
    }

    // epD5 closed blocks deposit
    @Test
    public void depositClosed() {
        Account acc = new Account("a1001", 1000.0, "Closed");
        assertEquals(false, acc.deposit(100));
        assertEquals(1000.0, acc.getBalance(), delta);
    }

    // epD6 unverified blocks deposit
    @Test
    public void depositUnverified() {
        Account acc = new Account("a1001", 1000.0, "Unverified");
        assertEquals(false, acc.deposit(100));
        assertEquals(1000.0, acc.getBalance(), delta);
    }

    // deposit bva

    // bvaD1 below 0
    @Test
    public void depositBelowZero() {
        Account acc = new Account("a1001", 1000.0, "Verified");
        assertEquals(false, acc.deposit(-0.01));
        assertEquals(1000.0, acc.getBalance(), delta);
    }

    // bvaD2 at 0
    @Test
    public void depositZero() {
        Account acc = new Account("a1001", 1000.0, "Verified");
        assertEquals(false, acc.deposit(0.00));
        assertEquals(1000.0, acc.getBalance(), delta);
    }

    // bvaD3 above 0
    @Test
    public void depositAboveZero() {
        Account acc = new Account("a1001", 1000.0, "Verified");
        assertEquals(true, acc.deposit(0.01));
        assertEquals(1000.01, acc.getBalance(), delta);
    }

    // withdraw ep

    // epW1 negative withdraw fails
    @Test
    public void negativeWithdraw() {
        Account acc = new Account("a1001", 100.0, "Verified");
        assertEquals(false, acc.withdraw(-50));
        assertEquals(100.0, acc.getBalance(), delta);
    }

    // bb02 epW2 valid withdraw
    @Test
    public void validWithdraw() {
        Account acc = new Account("a1001", 100.0, "Verified");
        assertEquals(true, acc.withdraw(50));
        assertEquals(50.0, acc.getBalance(), delta);
    }

    // bb03 epW3 overdraft fails
    @Test
    public void overdraft() {
        Account acc = new Account("a1001", 100.0, "Verified");
        assertEquals(false, acc.withdraw(500));
        assertEquals(100.0, acc.getBalance(), delta);
    }

    // epW4 suspended blocks withdraw
    @Test
    public void withdrawSuspended() {
        Account acc = new Account("a1001", 100.0, "Suspended");
        assertEquals(false, acc.withdraw(50));
        assertEquals(100.0, acc.getBalance(), delta);
    }

    // epW5 closed blocks withdraw
    @Test
    public void withdrawClosed() {
        Account acc = new Account("a1001", 100.0, "Closed");
        assertEquals(false, acc.withdraw(50));
        assertEquals(100.0, acc.getBalance(), delta);
    }

    // epW6 unverified blocks withdraw
    @Test
    public void withdrawUnverified() {
        Account acc = new Account("a1001", 100.0, "Unverified");
        assertEquals(false, acc.withdraw(50));
        assertEquals(100.0, acc.getBalance(), delta);
    }

    // withdraw bva

    // bvaW1 below 0
    @Test
    public void withdrawBelowZero() {
        Account acc = new Account("a1001", 500.0, "Verified");
        assertEquals(false, acc.withdraw(-0.01));
        assertEquals(500.0, acc.getBalance(), delta);
    }

    // bvaW2 at 0
    @Test
    public void withdrawZero() {
        Account acc = new Account("a1001", 500.0, "Verified");
        assertEquals(false, acc.withdraw(0.00));
        assertEquals(500.0, acc.getBalance(), delta);
    }

    // bvaW3 above 0
    @Test
    public void withdrawAboveZero() {
        Account acc = new Account("a1001", 500.0, "Verified");
        assertEquals(true, acc.withdraw(0.01));
        assertEquals(499.99, acc.getBalance(), delta);
    }

    // bvaW4 below balance
    @Test
    public void withdrawBelowBalance() {
        Account acc = new Account("a1001", 500.0, "Verified");
        assertEquals(true, acc.withdraw(499.99));
        assertEquals(0.01, acc.getBalance(), delta);
    }

    // bvaW5 at balance
    @Test
    public void withdrawAllBalance() {
        Account acc = new Account("a1001", 500.0, "Verified");
        assertEquals(true, acc.withdraw(500.00));
        assertEquals(0.0, acc.getBalance(), delta);
    }

    // bvaW6 above balance
    @Test
    public void withdrawAboveBalance() {
        Account acc = new Account("a1001", 500.0, "Verified");
        assertEquals(false, acc.withdraw(500.01));
        assertEquals(500.0, acc.getBalance(), delta);
    }

    // transfer ep

    // epT1 negative transfer fails
    @Test
    public void transferNegative() {
        AccountService service = new AccountService();
        ClientController controller = new ClientController(service);
        Account src = new Account("a1001", 5000.0, "Verified");
        Account dst = new Account("a2002", 0.0, "Verified");
        service.addAccount(src);
        service.addAccount(dst);

        assertEquals(failMsg, controller.handleTransfer("a1001", "a2002", -100));
        assertEquals(5000.0, src.getBalance(), delta);
        assertEquals(0.0, dst.getBalance(), delta);
    }

    // epT2 valid transfer
    @Test
    public void validTransfer() {
        AccountService service = new AccountService();
        ClientController controller = new ClientController(service);
        Account src = new Account("a1001", 5000.0, "Verified");
        Account dst = new Account("a2002", 0.0, "Verified");
        service.addAccount(src);
        service.addAccount(dst);

        assertEquals("Transfer successful", controller.handleTransfer("a1001", "a2002", 500));
        assertEquals(4500.0, src.getBalance(), delta);
        assertEquals(500.0, dst.getBalance(), delta);
    }

    // epT3 over limit fails
    @Test
    public void transferOverLimit() {
        AccountService service = new AccountService();
        ClientController controller = new ClientController(service);
        Account src = new Account("a1001", 5000.0, "Verified");
        Account dst = new Account("a2002", 0.0, "Verified");
        service.addAccount(src);
        service.addAccount(dst);

        assertEquals(failMsg, controller.handleTransfer("a1001", "a2002", 1500));
        assertEquals(5000.0, src.getBalance(), delta);
        assertEquals(0.0, dst.getBalance(), delta);
    }

    // epT4 over balance fails
    @Test
    public void transferOverBalance() {
        AccountService service = new AccountService();
        ClientController controller = new ClientController(service);
        Account src = new Account("a1001", 300.0, "Verified");
        Account dst = new Account("a2002", 0.0, "Verified");
        service.addAccount(src);
        service.addAccount(dst);

        assertEquals(failMsg, controller.handleTransfer("a1001", "a2002", 500));
        assertEquals(300.0, src.getBalance(), delta);
        assertEquals(0.0, dst.getBalance(), delta);
    }

    // epT5 from suspended fails
    @Test
    public void transferFromSuspended() {
        AccountService service = new AccountService();
        ClientController controller = new ClientController(service);
        Account src = new Account("a1001", 1000.0, "Suspended");
        Account dst = new Account("a2002", 0.0, "Verified");
        service.addAccount(src);
        service.addAccount(dst);

        assertEquals(failMsg, controller.handleTransfer("a1001", "a2002", 100));
        assertEquals(1000.0, src.getBalance(), delta);
        assertEquals(0.0, dst.getBalance(), delta);
    }

    // epT6 from closed fails
    @Test
    public void transferFromClosed() {
        AccountService service = new AccountService();
        ClientController controller = new ClientController(service);
        Account src = new Account("a1001", 1000.0, "Closed");
        Account dst = new Account("a2002", 0.0, "Verified");
        service.addAccount(src);
        service.addAccount(dst);

        assertEquals(failMsg, controller.handleTransfer("a1001", "a2002", 100));
        assertEquals(1000.0, src.getBalance(), delta);
        assertEquals(0.0, dst.getBalance(), delta);
    }

    // epT7 from unverified fails
    @Test
    public void transferFromUnverified() {
        AccountService service = new AccountService();
        ClientController controller = new ClientController(service);
        Account src = new Account("a1001", 1000.0, "Unverified");
        Account dst = new Account("a2002", 0.0, "Verified");
        service.addAccount(src);
        service.addAccount(dst);

        assertEquals(failMsg, controller.handleTransfer("a1001", "a2002", 100));
        assertEquals(1000.0, src.getBalance(), delta);
        assertEquals(0.0, dst.getBalance(), delta);
    }

    // epT8 to suspended fails
    @Test
    public void transferToSuspended() {
        AccountService service = new AccountService();
        ClientController controller = new ClientController(service);
        Account src = new Account("a1001", 1000.0, "Verified");
        Account dst = new Account("a2002", 0.0, "Suspended");
        service.addAccount(src);
        service.addAccount(dst);

        assertEquals(failMsg, controller.handleTransfer("a1001", "a2002", 100));
        assertEquals(1000.0, src.getBalance(), delta);
        assertEquals(0.0, dst.getBalance(), delta);
    }

    // epT9 to closed fails
    @Test
    public void transferToClosed() {
        AccountService service = new AccountService();
        ClientController controller = new ClientController(service);
        Account src = new Account("a1001", 1000.0, "Verified");
        Account dst = new Account("a2002", 0.0, "Closed");
        service.addAccount(src);
        service.addAccount(dst);

        assertEquals(failMsg, controller.handleTransfer("a1001", "a2002", 100));
        assertEquals(1000.0, src.getBalance(), delta);
        assertEquals(0.0, dst.getBalance(), delta);
    }

    // epT10 to unverified works
    @Test
    public void transferToUnverified() {
        AccountService service = new AccountService();
        ClientController controller = new ClientController(service);
        Account src = new Account("a1001", 1000.0, "Verified");
        Account dst = new Account("a2002", 0.0, "Unverified");
        service.addAccount(src);
        service.addAccount(dst);

        assertEquals("Transfer successful", controller.handleTransfer("a1001", "a2002", 100));
        assertEquals(900.0, src.getBalance(), delta);
        assertEquals(100.0, dst.getBalance(), delta);
    }

    // epT11 missing target fails
    @Test
    public void transferToMissing() {
        AccountService service = new AccountService();
        ClientController controller = new ClientController(service);
        Account src = new Account("a1001", 1000.0, "Verified");
        service.addAccount(src);

        assertEquals("Transfer failed: Account not found",
                controller.handleTransfer("a1001", "a9999", 100));
        assertEquals(1000.0, src.getBalance(), delta);
    }

    // epT12 daily total within limit
    @Test
    public void dailyWithinLimit() {
        AccountService service = new AccountService();
        ClientController controller = new ClientController(service);
        Account src = new Account("a1001", 5000.0, "Verified");
        Account dst = new Account("a2002", 0.0, "Verified");
        service.addAccount(src);
        service.addAccount(dst);

        assertEquals("Transfer successful", controller.handleTransfer("a1001", "a2002", 300));
        assertEquals("Transfer successful", controller.handleTransfer("a1001", "a2002", 300));
        assertEquals(4400.0, src.getBalance(), delta);
        assertEquals(600.0, dst.getBalance(), delta);
    }

    // epT13 daily total over limit
    @Test
    public void dailyLimit() {
        AccountService service = new AccountService();
        ClientController controller = new ClientController(service);
        Account src = new Account("a1001", 5000.0, "Verified");
        Account dst = new Account("a2002", 0.0, "Verified");
        service.addAccount(src);
        service.addAccount(dst);

        assertEquals("Transfer successful", controller.handleTransfer("a1001", "a2002", 600));
        // 1100 over daily limit
        assertEquals(failMsg, controller.handleTransfer("a1001", "a2002", 500));
        assertEquals(4400.0, src.getBalance(), delta);
        assertEquals(600.0, dst.getBalance(), delta);
    }

    // transfer bva

    // bvaT1 below 0
    @Test
    public void transferBelowZero() {
        AccountService service = new AccountService();
        ClientController controller = new ClientController(service);
        Account src = new Account("a1001", 5000.0, "Verified");
        Account dst = new Account("a2002", 0.0, "Verified");
        service.addAccount(src);
        service.addAccount(dst);

        assertEquals(failMsg, controller.handleTransfer("a1001", "a2002", -0.01));
        assertEquals(5000.0, src.getBalance(), delta);
        assertEquals(0.0, dst.getBalance(), delta);
    }

    // bvaT2 at 0
    @Test
    public void transferZero() {
        AccountService service = new AccountService();
        ClientController controller = new ClientController(service);
        Account src = new Account("a1001", 5000.0, "Verified");
        Account dst = new Account("a2002", 0.0, "Verified");
        service.addAccount(src);
        service.addAccount(dst);

        assertEquals(failMsg, controller.handleTransfer("a1001", "a2002", 0.00));
        assertEquals(5000.0, src.getBalance(), delta);
        assertEquals(0.0, dst.getBalance(), delta);
    }

    // bvaT3 above 0
    @Test
    public void transferAboveZero() {
        AccountService service = new AccountService();
        ClientController controller = new ClientController(service);
        Account src = new Account("a1001", 5000.0, "Verified");
        Account dst = new Account("a2002", 0.0, "Verified");
        service.addAccount(src);
        service.addAccount(dst);

        assertEquals("Transfer successful", controller.handleTransfer("a1001", "a2002", 0.01));
        assertEquals(4999.99, src.getBalance(), delta);
        assertEquals(0.01, dst.getBalance(), delta);
    }

    // bvaT4 below limit
    @Test
    public void transferBelowLimit() {
        AccountService service = new AccountService();
        ClientController controller = new ClientController(service);
        Account src = new Account("a1001", 5000.0, "Verified");
        Account dst = new Account("a2002", 0.0, "Verified");
        service.addAccount(src);
        service.addAccount(dst);

        assertEquals("Transfer successful", controller.handleTransfer("a1001", "a2002", 999.99));
        assertEquals(4000.01, src.getBalance(), delta);
        assertEquals(999.99, dst.getBalance(), delta);
    }

    // bvaT5 at limit
    @Test
    public void transferAtLimit() {
        AccountService service = new AccountService();
        ClientController controller = new ClientController(service);
        Account src = new Account("a1001", 5000.0, "Verified");
        Account dst = new Account("a2002", 0.0, "Verified");
        service.addAccount(src);
        service.addAccount(dst);

        assertEquals("Transfer successful", controller.handleTransfer("a1001", "a2002", 1000.00));
        assertEquals(4000.0, src.getBalance(), delta);
        assertEquals(1000.0, dst.getBalance(), delta);
    }

    // bvaT6 above limit
    @Test
    public void transferAboveLimit() {
        AccountService service = new AccountService();
        ClientController controller = new ClientController(service);
        Account src = new Account("a1001", 5000.0, "Verified");
        Account dst = new Account("a2002", 0.0, "Verified");
        service.addAccount(src);
        service.addAccount(dst);

        assertEquals(failMsg, controller.handleTransfer("a1001", "a2002", 1000.01));
        assertEquals(5000.0, src.getBalance(), delta);
        assertEquals(0.0, dst.getBalance(), delta);
    }

    // bvaT7 below balance
    @Test
    public void transferBelowBalance() {
        AccountService service = new AccountService();
        ClientController controller = new ClientController(service);
        Account src = new Account("a1001", 300.0, "Verified");
        Account dst = new Account("a2002", 0.0, "Verified");
        service.addAccount(src);
        service.addAccount(dst);

        assertEquals("Transfer successful", controller.handleTransfer("a1001", "a2002", 299.99));
        assertEquals(0.01, src.getBalance(), delta);
        assertEquals(299.99, dst.getBalance(), delta);
    }

    // bvaT8 at balance
    @Test
    public void transferAllBalance() {
        AccountService service = new AccountService();
        ClientController controller = new ClientController(service);
        Account src = new Account("a1001", 300.0, "Verified");
        Account dst = new Account("a2002", 0.0, "Verified");
        service.addAccount(src);
        service.addAccount(dst);

        assertEquals("Transfer successful", controller.handleTransfer("a1001", "a2002", 300.00));
        assertEquals(0.0, src.getBalance(), delta);
        assertEquals(300.0, dst.getBalance(), delta);
    }

    // bvaT9 above balance
    @Test
    public void transferAboveBalance() {
        AccountService service = new AccountService();
        ClientController controller = new ClientController(service);
        Account src = new Account("a1001", 300.0, "Verified");
        Account dst = new Account("a2002", 0.0, "Verified");
        service.addAccount(src);
        service.addAccount(dst);

        assertEquals(failMsg, controller.handleTransfer("a1001", "a2002", 300.01));
        assertEquals(300.0, src.getBalance(), delta);
        assertEquals(0.0, dst.getBalance(), delta);
    }

    // bvaT10 daily below limit
    @Test
    public void dailyBelowLimit() {
        AccountService service = new AccountService();
        ClientController controller = new ClientController(service);
        Account src = new Account("a1001", 5000.0, "Verified");
        Account dst = new Account("a2002", 0.0, "Verified");
        service.addAccount(src);
        service.addAccount(dst);

        assertEquals("Transfer successful", controller.handleTransfer("a1001", "a2002", 600));
        assertEquals("Transfer successful", controller.handleTransfer("a1001", "a2002", 399.99));
        assertEquals(4000.01, src.getBalance(), delta);
        assertEquals(999.99, dst.getBalance(), delta);
    }

    // bvaT11 daily at limit
    @Test
    public void dailyAtLimit() {
        AccountService service = new AccountService();
        ClientController controller = new ClientController(service);
        Account src = new Account("a1001", 5000.0, "Verified");
        Account dst = new Account("a2002", 0.0, "Verified");
        service.addAccount(src);
        service.addAccount(dst);

        assertEquals("Transfer successful", controller.handleTransfer("a1001", "a2002", 600));
        assertEquals("Transfer successful", controller.handleTransfer("a1001", "a2002", 400));
        assertEquals(4000.0, src.getBalance(), delta);
        assertEquals(1000.0, dst.getBalance(), delta);
    }

    // bvaT12 daily above limit
    @Test
    public void dailyAboveLimit() {
        AccountService service = new AccountService();
        ClientController controller = new ClientController(service);
        Account src = new Account("a1001", 5000.0, "Verified");
        Account dst = new Account("a2002", 0.0, "Verified");
        service.addAccount(src);
        service.addAccount(dst);

        assertEquals("Transfer successful", controller.handleTransfer("a1001", "a2002", 600));
        assertEquals(failMsg, controller.handleTransfer("a1001", "a2002", 400.01));
        assertEquals(4400.0, src.getBalance(), delta);
        assertEquals(600.0, dst.getBalance(), delta);
    }

    // messages

    // msg1 deposit success message
    @Test
    public void depositMessage() {
        AccountService service = new AccountService();
        ClientController controller = new ClientController(service);
        Account acc = new Account("a1001", 1000.0, "Verified");
        service.addAccount(acc);

        assertEquals("Deposit successful", controller.handleDeposit("a1001", 100));
        assertEquals(1100.0, acc.getBalance(), delta);
    }

    // msg2 deposit fail message
    @Test
    public void depositFailMessage() {
        AccountService service = new AccountService();
        ClientController controller = new ClientController(service);
        Account acc = new Account("a1001", 1000.0, "Verified");
        service.addAccount(acc);

        assertEquals("Deposit failed: Invalid amount or account closed",
                controller.handleDeposit("a1001", -5));
        assertEquals(1000.0, acc.getBalance(), delta);
    }

    // msg3 withdraw success message
    @Test
    public void withdrawMessage() {
        AccountService service = new AccountService();
        ClientController controller = new ClientController(service);
        Account acc = new Account("a1001", 1000.0, "Verified");
        service.addAccount(acc);

        assertEquals("Withdrawal successful", controller.handleWithdrawal("a1001", 100));
        assertEquals(900.0, acc.getBalance(), delta);
    }

    // msg4 withdraw fail message
    @Test
    public void withdrawFailMessage() {
        AccountService service = new AccountService();
        ClientController controller = new ClientController(service);
        Account acc = new Account("a1001", 1000.0, "Verified");
        service.addAccount(acc);

        assertEquals("Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
                controller.handleWithdrawal("a1001", 5000));
        assertEquals(1000.0, acc.getBalance(), delta);
    }

    // msg5 missing account message
    @Test
    public void depositMissingAccount() {
        AccountService service = new AccountService();
        ClientController controller = new ClientController(service);

        assertEquals("Deposit failed: Invalid amount or account closed",
                controller.handleDeposit("a9999", 100));
    }

}
