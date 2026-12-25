import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
 
import org.junit.jupiter.api.BeforeEach;
 
public class State_testing {


    private Account account;

    @BeforeEach
    public void setUp() { // T1 Register: a new account starts Unverified
        account = new Account("ACC-1", 100.0, "Unverified");
    }

    // state coverage

    @Test
    public void checkUnverified() {
        assertEquals("Unverified", account.getStatus());
    }

    @Test
    public void checkVerified() {
        assertEquals("Unverified", account.getStatus());
        account.updateStatus("Verify");
        assertEquals("Verified", account.getStatus());
    }

    @Test
    public void checkSuspended() {
        assertEquals("Unverified", account.getStatus());
        account.updateStatus("Verify");
        assertEquals("Verified", account.getStatus());
        account.updateStatus("Violation");
        assertEquals("Suspended", account.getStatus());
    }

    @Test
    public void checkClosed() {
        assertEquals("Unverified", account.getStatus());
        account.updateStatus("Verify");
        assertEquals("Verified", account.getStatus());
        account.updateStatus("Violation");
        assertEquals("Suspended", account.getStatus());
        account.updateStatus("AdminAction");
        assertEquals("Closed", account.getStatus());
    }

    // event coverage
    
    @Test
    public void checkevents() {
        assertEquals("Unverified", account.getStatus());   // T1 Register
        account.updateStatus("Verify");
        assertEquals("Verified", account.getStatus());     // T2 AdminVerify
        account.updateStatus("Violation");
        assertEquals("Suspended", account.getStatus());    // T4 Violation
        account.updateStatus("Appeal");
        assertEquals("Verified", account.getStatus());     // T6 Appeal
        account.updateStatus("AdminAction");
        assertEquals("Closed", account.getStatus());       // T5 AdminClose (from Verified)
    }
    
 
    // transition coverage
    // Path A: T1, T2, T4, T7
    @Test
    public void checkPathA() {
        assertEquals("Unverified", account.getStatus());   // T1 Register
        account.updateStatus("Verify");
        assertEquals("Verified", account.getStatus());     // T2 AdminVerify
        account.updateStatus("Violation");
        assertEquals("Suspended", account.getStatus());    // T4 Violation
        account.updateStatus("AdminAction");
        assertEquals("Closed", account.getStatus());       // T7 AdminClose (from Suspended)
    }

    // Path B: T1, T2, T4, T6, T5
    @Test
    public void checkPathB() {
        assertEquals("Unverified", account.getStatus());   // T1 Register
        account.updateStatus("Verify");
        assertEquals("Verified", account.getStatus());     // T2 AdminVerify
        account.updateStatus("Violation");
        assertEquals("Suspended", account.getStatus());    // T4 Violation
        account.updateStatus("Appeal");
        assertEquals("Verified", account.getStatus());     // T6 Appeal
        account.updateStatus("AdminAction");
        assertEquals("Closed", account.getStatus());       // T5 AdminClose (from Verified)
    }

    // Path D: T1, T3
    @Test
    public void checkPathD() {
        assertEquals("Unverified", account.getStatus());   // T1 Register
        account.updateStatus("AdminAction");
        assertEquals("Closed", account.getStatus());       // T3 AdminReject
    }

}