import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.BindException;
import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

// Selenium UI tests for login.html, dashboard.html and admin.html.
// Starts WebServer once (needs to run with the proj folder as working directory)
// and drives Chrome against http://localhost:8080.
public class UiTests {

    private static final double delta = 0.001;
    private static final String url = "http://localhost:8080/";
    private static final String failMsg =
            "Transfer failed: Check status, balance, or transfer limit ($1000.0)";
    private static final String amountMsg = "Amount must be a positive number.";

    private WebDriver driver;

    @BeforeAll
    public static void startServer() throws Exception {
        try {
            WebServer.main(new String[0]);
        } catch (BindException e) {
            // already started by integrationTesting
        }
    }

    @BeforeEach
    public void setUp() {
        driver = new ChromeDriver();
        driver.get(url);
    }

    @AfterEach
    public void tearDown() {
        driver.quit();
    }

    // fills the login form; role can be "" to select none
    private void login(String clientId, String pin, String role) {
        driver.findElement(By.id("clientId")).sendKeys(clientId);
        driver.findElement(By.id("password")).sendKeys(pin);
        if (role.equals("Client")) driver.findElement(By.id("roleClient")).click();
        if (role.equals("Administrator")) driver.findElement(By.id("roleAdmin")).click();
        submit("loginBtn");
    }

    // clicks a submit button and waits for the next page to load
    private void submit(String buttonId) {
        WebElement button = driver.findElement(By.id(buttonId));
        button.click();
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3)).until(ExpectedConditions.stalenessOf(button));
        } catch (TimeoutException e) {
            // page didn't change, e.g. the browser blocked an invalid pin
        }
    }

    private void doTransaction(String amount, String buttonId) {
        driver.findElement(By.id("amount")).sendKeys(amount);
        submit(buttonId);
    }

    private String text(String id) {
        return driver.findElement(By.id(id)).getText();
    }

    private boolean enabled(String id) {
        return driver.findElement(By.id(id)).isEnabled();
    }

    private double balance() {
        return Double.parseDouble(text("balance"));
    }

    // status cell of an account in the admin table
    private String adminStatus(String number) {
        return driver.findElement(By.cssSelector("#row-" + number + " .status")).getText();
    }

    // login

    // ui1 blank client id shows error
    @Test
    public void blankClientId() {
        login("", "1234", "Client");
        assertEquals("Client ID cannot be blank.", text("error"));
    }

    // ui2 wrong client id format shows error
    @Test
    public void wrongClientIdFormat() {
        login("ACC-12", "1234", "Client");
        assertEquals("Invalid format. Expected format: ACC-XXXX.", text("error"));
    }

    // ui3 no role selected shows error
    @Test
    public void noRoleSelected() {
        login("ACC-1001", "1234", "");
        assertEquals("Please select a user role.", text("error"));
    }

    // ui4 unknown account shows error
    @Test
    public void unknownAccount() {
        login("ACC-9999", "1234", "Client");
        assertEquals("Account not found.", text("error"));
    }

    // ui5 short pin blocked by the browser, stays on login
    @Test
    public void shortPin() {
        login("ACC-1001", "12", "Client");
        assertEquals("Login", driver.getTitle());
    }

    // ui6 pin with special chars blocked by the browser, stays on login
    @Test
    public void specialCharPin() {
        login("ACC-1001", "12#4", "Client");
        assertEquals("Login", driver.getTitle());
    }

    // ui7 client goes to their dashboard
    @Test
    public void clientLogin() {
        login("ACC-1001", "1234", "Client");
        assertEquals("Client Dashboard", driver.getTitle());
        assertEquals("ACC-1001", text("accountNumber"));
        assertEquals("John Doe", text("clientName"));
    }

    // ui8 admin goes to admin dashboard
    @Test
    public void adminLogin() {
        login("ACC-0001", "1234", "Administrator");
        assertEquals("Admin Dashboard", driver.getTitle());
    }

    // dashboard buttons by state

    // ui9 verified all buttons enabled
    @Test
    public void verifiedButtons() {
        login("ACC-1001", "1234", "Client");
        assertEquals("Verified", text("status"));
        assertEquals(true, enabled("depositBtn"));
        assertEquals(true, enabled("withdrawBtn"));
        assertEquals(true, enabled("transferBtn"));
    }

    // ui10 suspended only deposit enabled
    @Test
    public void suspendedButtons() {
        login("ACC-1002", "1234", "Client");
        assertEquals("Suspended", text("status"));
        assertEquals(true, enabled("depositBtn"));
        assertEquals(false, enabled("withdrawBtn"));
        assertEquals(false, enabled("transferBtn"));
    }

    // ui11 closed all buttons disabled
    @Test
    public void closedButtons() {
        login("ACC-1003", "1234", "Client");
        assertEquals("Closed", text("status"));
        assertEquals(false, enabled("depositBtn"));
        assertEquals(false, enabled("withdrawBtn"));
        assertEquals(false, enabled("transferBtn"));
    }

    // ui12 unverified all buttons disabled
    @Test
    public void unverifiedButtons() {
        login("ACC-1004", "1234", "Client");
        assertEquals("Unverified", text("status"));
        assertEquals(false, enabled("depositBtn"));
        assertEquals(false, enabled("withdrawBtn"));
        assertEquals(false, enabled("transferBtn"));
    }

    // dashboard input validation

    // ui13 negative amount shows inline error
    @Test
    public void negativeAmount() {
        login("ACC-1001", "1234", "Client");
        double before = balance();
        doTransaction("-50", "depositBtn");
        assertEquals(amountMsg, text("amountError"));
        assertEquals(before, balance(), delta);
    }

    // ui14 zero amount shows inline error
    @Test
    public void zeroAmount() {
        login("ACC-1001", "1234", "Client");
        double before = balance();
        doTransaction("0", "depositBtn");
        assertEquals(amountMsg, text("amountError"));
        assertEquals(before, balance(), delta);
    }

    // ui15 non numeric amount shows inline error
    @Test
    public void textAmount() {
        login("ACC-1001", "1234", "Client");
        double before = balance();
        doTransaction("abc", "depositBtn");
        assertEquals(amountMsg, text("amountError"));
        assertEquals(before, balance(), delta);
    }

    // dashboard transactions

    // ui16 valid deposit updates balance and shows message
    @Test
    public void depositUpdatesBalance() {
        login("ACC-1001", "1234", "Client");
        double before = balance();
        doTransaction("100", "depositBtn");
        assertEquals("Deposit successful", text("notification"));
        assertEquals(before + 100, balance(), delta);
    }

    // ui17 valid withdraw updates balance and shows message
    @Test
    public void withdrawUpdatesBalance() {
        login("ACC-1001", "1234", "Client");
        double before = balance();
        doTransaction("50", "withdrawBtn");
        assertEquals("Withdrawal successful", text("notification"));
        assertEquals(before - 50, balance(), delta);
    }

    // ui18 transfer over the limit shows fail message
    @Test
    public void transferOverLimit() {
        login("ACC-1001", "1234", "Client");
        double before = balance();
        driver.findElement(By.id("targetAccount")).sendKeys("ACC-1002");
        doTransaction("1500", "transferBtn");
        assertEquals(failMsg, text("notification"));
        assertEquals(before, balance(), delta);
    }

    // admin

    // ui19 table shows each account status
    @Test
    public void adminTableStatuses() {
        login("ACC-0001", "1234", "Administrator");
        assertEquals("Suspended", adminStatus("ACC-1002"));
        assertEquals("Closed", adminStatus("ACC-1003"));
        assertEquals("Unverified", adminStatus("ACC-1004"));
    }

    // ui20 closed account has no actions
    @Test
    public void adminClosedButtons() {
        login("ACC-0001", "1234", "Administrator");
        assertEquals(false, enabled("verify-ACC-1003"));
        assertEquals(false, enabled("suspend-ACC-1003"));
        assertEquals(false, enabled("close-ACC-1003"));
        assertEquals(false, enabled("appeal-ACC-1003"));
    }

    // ui21 verified account can only be suspended or closed
    @Test
    public void adminVerifiedButtons() {
        login("ACC-0001", "1234", "Administrator");
        assertEquals(false, enabled("verify-ACC-1001"));
        assertEquals(true, enabled("suspend-ACC-1001"));
        assertEquals(true, enabled("close-ACC-1001"));
        assertEquals(false, enabled("appeal-ACC-1001"));
    }

    // ui22 suspend then appeal updates the table and the audit log
    // (ends back on Verified so the other tests are not affected)
    @Test
    public void adminSuspendAndAppeal() {
        login("ACC-0001", "1234", "Administrator");
        submit("suspend-ACC-1001");
        assertEquals("Suspended", adminStatus("ACC-1001"));
        assertEquals(true, text("auditLog").contains("Violation on ACC-1001: Verified -> Suspended"));

        submit("appeal-ACC-1001");
        assertEquals("Verified", adminStatus("ACC-1001"));
        assertEquals(true, text("auditLog").contains("Appeal on ACC-1001: Suspended -> Verified"));
    }
}
