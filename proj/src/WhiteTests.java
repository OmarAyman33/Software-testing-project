import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class WhiteTests {

    private static final double delta = 0.001;

    // deposit
    // wbD1 closed covers d1 true
    @Test
    public void depositClosedPath() {
        Account acc = new Account("a1001", 1000.0, "Closed");
        assertEquals(false, acc.deposit(100));
        assertEquals(1000.0, acc.getBalance(), delta);
    }

    // wbD3 valid covers d1 false
    @Test
    public void depositValidPath() {
        Account acc = new Account("a1001", 1000.0, "Verified");
        assertEquals(true, acc.deposit(100));
        assertEquals(1100.0, acc.getBalance(), delta);
    }

    // withdraw
    // wbW1 closed covers w1 true
    @Test
    public void withdrawClosedPath() {
        Account acc = new Account("a1001", 500.0, "Closed");
        assertEquals(false, acc.withdraw(100));
        assertEquals(500.0, acc.getBalance(), delta);
    }


    // wbW3 negative amount covers w1 true
    @Test
    public void withdrawNegativePath() {
        Account acc = new Account("a1001", 500.0, "Verified");
        assertEquals(false, acc.withdraw(-50));
        assertEquals(500.0, acc.getBalance(), delta);
    }

    // wbW4 overdraft covers w1 false w2 true
    @Test
    public void withdrawOverdraftPath() {
        Account acc = new Account("a1001", 500.0, "Verified");
        assertEquals(false, acc.withdraw(600));
        assertEquals(500.0, acc.getBalance(), delta);
    }

    // wbW5 valid covers w1 false w2 false
    @Test
    public void withdrawValidPath() {
        Account acc = new Account("a1001", 500.0, "Verified");
        assertEquals(true, acc.withdraw(200));
        assertEquals(300.0, acc.getBalance(), delta);
    }

    // validateTransactionMetrics
    // wbC1 closed covers v1 true
    @Test
    public void metricsClosedPath() {
        assertEquals(false, TransactionProcessor.validateTransactionMetrics(100, 5000, "Closed", 700));
    }

    // wbC2 negative amount covers v1 false v2 true
    @Test
    public void metricsNegativePath() {
        assertEquals(false, TransactionProcessor.validateTransactionMetrics(-10, 5000, "Verified", 700));
    }

    // wbC3 suspended over 100 covers v2 false v3 true
    @Test
    public void metricsSuspendedHighPath() {
        assertEquals(false, TransactionProcessor.validateTransactionMetrics(200, 5000, "Suspended", 700));
    }


    // wbC5 low score high amount covers v4 true
    @Test
    public void metricsLowScoreHighPath() {
        assertEquals(false, TransactionProcessor.validateTransactionMetrics(800, 5000, "Verified", 500));
    }


    // wbC7 good score high amount covers v4 false
    @Test
    public void metricsGoodScoreHighPath() {
        assertEquals(true, TransactionProcessor.validateTransactionMetrics(800, 5000, "Verified", 700));
    }
}
