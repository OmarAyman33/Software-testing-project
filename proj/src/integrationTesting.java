import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.BindException;
import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

// Integration tests for the flow GUI -> ClientController -> AccountService -> Account.
// The GUI tests need the proj folder as working directory.
public class integrationTesting {

    private static final double delta = 0.001;
    private static final String withdrawFailMsg =
            "Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount";

    // stub service: returns a fixed result and remembers what the controller sent
    private static class AccountStub extends AccountService {
        boolean result;
        String calledWith = "not called";

        AccountStub(boolean result) {
            this.result = result;
        }

        @Override
        public boolean processDeposit(String accountNumber, double amount) {
            calledWith = accountNumber + " " + amount;
            return result;
        }

        @Override
        public boolean processWithdrawal(String accountNumber, double amount) {
            calledWith = accountNumber + " " + amount;
            return result;
        }
    }

    // First, we test the controller alone with a stub account service

    // it1 deposit reaches the service, success becomes the success message
    @Test
    public void stubDepositAccepted() {
        AccountStub service = new AccountStub(true);
        ClientController controller = new ClientController(service);
        assertEquals("Deposit successful", controller.handleDeposit("a1001", 100));
        assertEquals("a1001 100.0", service.calledWith);
    }

    // it2 deposit rejected by the service becomes the fail message
    @Test
    public void stubDepositRejected() {
        ClientController controller = new ClientController(new AccountStub(false));
        assertEquals("Deposit failed: Invalid amount or account closed",
                controller.handleDeposit("a1001", 100));
    }

    // it3 withdraw reaches the service, success becomes the success message
    @Test
    public void stubWithdrawAccepted() {
        AccountStub service = new AccountStub(true);
        ClientController controller = new ClientController(service);
        assertEquals("Withdrawal successful", controller.handleWithdrawal("a1001", 50));
        assertEquals("a1001 50.0", service.calledWith);
    }

    // it4 withdraw rejected by the service becomes the fail message
    @Test
    public void stubWithdrawRejected() {
        ClientController controller = new ClientController(new AccountStub(false));
        assertEquals(withdrawFailMsg, controller.handleWithdrawal("a1001", 50));
    }

    // controller -> real service -> account

    // it5 deposit then withdraw change the right account only
    @Test
    public void controllerUpdatesAccount() {
        AccountService service = new AccountService();
        ClientController controller = new ClientController(service);
        Account acc = new Account("a1001", 1000.0, "Verified");
        Account other = new Account("a2002", 500.0, "Verified");
        service.addAccount(acc);
        service.addAccount(other);

        assertEquals("Deposit successful", controller.handleDeposit("a1001", 200));
        assertEquals(1200.0, acc.getBalance(), delta);
        assertEquals("Withdrawal successful", controller.handleWithdrawal("a1001", 300));
        assertEquals(900.0, acc.getBalance(), delta);
        assertEquals(500.0, other.getBalance(), delta);
    }

    // it6 transfer moves the money between both accounts
    @Test
    public void controllerTransfersBetweenAccounts() {
        AccountService service = new AccountService();
        ClientController controller = new ClientController(service);
        Account src = new Account("a1001", 1000.0, "Verified");
        Account dst = new Account("a2002", 500.0, "Verified");
        service.addAccount(src);
        service.addAccount(dst);

        assertEquals("Transfer successful", controller.handleTransfer("a1001", "a2002", 400));
        assertEquals(600.0, src.getBalance(), delta);
        assertEquals(900.0, dst.getBalance(), delta);
    }

    // it7 closing the account makes the controller reject the deposit
    @Test
    public void controllerRejectsClosedAccount() {
        AccountService service = new AccountService();
        ClientController controller = new ClientController(service);
        Account acc = new Account("a1001", 1000.0, "Verified");
        service.addAccount(acc);

        acc.updateStatus("AdminAction");
        assertEquals("Deposit failed: Invalid amount or account closed",
                controller.handleDeposit("a1001", 100));
        assertEquals(1000.0, acc.getBalance(), delta);
    }

    // gui -> controller -> account

    private WebDriver driver;

    @BeforeAll
    public static void startServer() throws Exception {
        try {
            WebServer.main(new String[0]);
        } catch (BindException e) {
            // already started by UiTests
        }
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) driver.quit();
    }

    // opens the login page and logs in
    private void login(String clientId, String roleId) {
        if (driver == null) driver = new ChromeDriver();
        driver.get("http://localhost:8080/");
        driver.findElement(By.id("clientId")).sendKeys(clientId);
        driver.findElement(By.id("password")).sendKeys("1234");
        driver.findElement(By.id(roleId)).click();
        submit("loginBtn");
    }

    // clicks a submit button and waits for the next page to load
    private void submit(String buttonId) {
        WebElement button = driver.findElement(By.id(buttonId));
        button.click();
        new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.stalenessOf(button));
    }

    private String text(String id) {
        return driver.findElement(By.id(id)).getText();
    }

    private double balance() {
        return Double.parseDouble(text("balance"));
    }

    // it8 deposit clicked, message shown, and the balance is still there after a new login
    @Test
    public void guiDeposit() {
        login("ACC-1001", "roleClient");
        double before = balance();
        driver.findElement(By.id("amount")).sendKeys("100");
        submit("depositBtn");
        assertEquals("Deposit successful", text("notification"));

        login("ACC-1001", "roleClient");
        assertEquals(before + 100, balance(), delta);
    }

    // it9 withdraw clicked, message shown, and the balance is still there after a new login
    @Test
    public void guiWithdraw() {
        login("ACC-1001", "roleClient");
        double before = balance();
        driver.findElement(By.id("amount")).sendKeys("50");
        submit("withdrawBtn");
        assertEquals("Withdrawal successful", text("notification"));

        login("ACC-1001", "roleClient");
        assertEquals(before - 50, balance(), delta);
    }

    // it10 overdraft rejected by the account shows the fail message on the page
    @Test
    public void guiOverdraft() {
        login("ACC-1001", "roleClient");
        double before = balance();
        driver.findElement(By.id("amount")).sendKeys("999999");
        submit("withdrawBtn");
        assertEquals(withdrawFailMsg, text("notification"));
        assertEquals(before, balance(), delta);
    }

    // it11 transfer clicked, both dashboards show the new balances
    @Test
    public void guiTransfer() {
        login("ACC-1004", "roleClient");
        double targetBefore = balance();

        login("ACC-1001", "roleClient");
        double before = balance();
        driver.findElement(By.id("targetAccount")).sendKeys("ACC-1004");
        driver.findElement(By.id("amount")).sendKeys("25");
        submit("transferBtn");
        assertEquals("Transfer successful", text("notification"));
        assertEquals(before - 25, balance(), delta);

        login("ACC-1004", "roleClient");
        assertEquals(targetBefore + 25, balance(), delta);
    }

    // it12 admin suspends the account, the client dashboard gets locked
    // (appeals it back to Verified so the other tests are not affected)
    @Test
    public void guiSuspendLocksDashboard() {
        login("ACC-0001", "roleAdmin");
        submit("suspend-ACC-1001");

        login("ACC-1001", "roleClient");
        String status = text("status");
        boolean withdrawEnabled = driver.findElement(By.id("withdrawBtn")).isEnabled();
        boolean transferEnabled = driver.findElement(By.id("transferBtn")).isEnabled();

        login("ACC-0001", "roleAdmin");
        submit("appeal-ACC-1001");

        assertEquals("Suspended", status);
        assertEquals(false, withdrawEnabled);
        assertEquals(false, transferEnabled);
    }
}
