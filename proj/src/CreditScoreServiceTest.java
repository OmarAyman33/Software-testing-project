import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CreditScoreServiceTest {

    @Test
    @DisplayName("T24 verified + low value + minimum score is approved")
    void verifiedLowValueMinScoreApproved() {
        assertTrue(CreditScoreService.approve(300, 100.0, "Verified"));
    }

    @Test
    @DisplayName("T29 low-value boundary 500.00 is approved for any valid score")
    void lowValueBoundaryApproved() {
        assertTrue(CreditScoreService.approve(300, 500.0, "Verified"));
        assertTrue(CreditScoreService.approve(850, 500.0, "Verified"));
    }

    @Test
    @DisplayName("T30 high value 500.01 with score 599 is rejected")
    void highValueLowScoreRejected() {
        assertFalse(CreditScoreService.approve(599, 500.01, "Verified"));
    }

    @Test
    @DisplayName("T31 high value with score 600 is approved")
    void highValueThresholdScoreApproved() {
        assertTrue(CreditScoreService.approve(600, 500.01, "Verified"));
    }

    @Test
    @DisplayName("T32 high value with maximum score is approved")
    void highValueMaxScoreApproved() {
        assertTrue(CreditScoreService.approve(850, 1000.0, "Verified"));
    }

    @Test
    @DisplayName("T24 closed account is rejected even with a perfect score")
    void closedAccountRejected() {
        assertFalse(CreditScoreService.approve(850, 100.0, "Closed"));
    }

    @Test
    @DisplayName("T25 suspended account is rejected even with a perfect score")
    void suspendedAccountRejected() {
        assertFalse(CreditScoreService.approve(850, 100.0, "Suspended"));
    }

    @Test
    @DisplayName("T26 state check runs before score validation")
    void stateCheckBeforeRangeValidation() {
        assertFalse(CreditScoreService.approve(999, 100.0, "Closed"));
    }

    @Test
    @DisplayName("T27 score below 300 throws the exact PDF message")
    void scoreBelowMinThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> CreditScoreService.approve(299, 100.0, "Verified"));
        assertEquals("Invalid credit score. Score must be between 300 and 850.", ex.getMessage());
    }

    @Test
    @DisplayName("T28 score above 850 throws the exact PDF message")
    void scoreAboveMaxThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> CreditScoreService.approve(851, 100.0, "Verified"));
        assertEquals("Invalid credit score. Score must be between 300 and 850.", ex.getMessage());
    }

    @Test
    @DisplayName("T33 minimum and maximum valid scores do not throw on low value")
    void minAndMaxScoreBoundariesValid() {
        assertTrue(CreditScoreService.approve(300, 500.0, "Verified"));
        assertTrue(CreditScoreService.approve(850, 500.0, "Verified"));
    }

    @Test
    @DisplayName("high-value denial message matches the PDF exactly")
    void highValueDenialMessageExact() {
        assertEquals("Transaction denied: Credit score below 600 threshold for high-value requests.",
            CreditScoreService.HIGH_VALUE_DENIED);
    }
}
