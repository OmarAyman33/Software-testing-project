# TDD Implementation — CreditScoreService

Strict Test-Driven Development (TDD) implementation of the **Client Credit Score Check**
feature for the banking system project.

- **Date:** 2026-12-25
- **Branch:** `Adham7843/tdd-credit-score-impl`
- **Stack:** Java 17, JUnit 5 (JUnit Platform Console 1.11.4), IntelliJ IDEA 2026.2.4
- **Final result:** `CreditScoreServiceTest` 12/12 passed; full regression 30/30 passed

---

## 1. What was implemented

`CreditScoreService.approve(int creditScore, double amount, String accountStatus)` applies these
rules in order:

1. If the account status is `"Closed"` or `"Suspended"`, return `false` immediately (before score
   validation, no exception).
2. A valid credit score is in `300..850` inclusive. Anything outside throws
   `IllegalArgumentException` with the exact message in `INVALID_SCORE`.
3. For an operational account:
   - `amount <= 500.00` -> return `true` for any valid score.
   - `amount > 500.00` -> return `true` if `creditScore >= 600`, otherwise `false`.
4. Public exact-message constants:
   - `INVALID_SCORE = "Invalid credit score. Score must be between 300 and 850."`
   - `HIGH_VALUE_DENIED = "Transaction denied: Credit score below 600 threshold for high-value requests."`

### Files

| File | Purpose |
|---|---|
| `proj/src/CreditScoreService.java` | Final production implementation |
| `proj/src/CreditScoreServiceTest.java` | Final 12-test JUnit 5 suite |
| `drafts/tdd-proof/strict/clean-junit.ps1` | Display-only JUnit output formatter |
| `drafts/tdd-proof/strict/` | 52 strict TDD screenshots |
| `drafts/tdd-proof/TDD-SUBMISSION-REPORT_SELFCONTAINED.html` | Self-contained strict TDD report |
| `drafts/tdd-proof/TDD-SUBMISSION-REPORT.pdf` | PDF report (57 pages, 52 images) |
| `drafts/tdd-proof/final-verify.txt` | Final command-line verification log |

---

## 2. Strict TDD loop

For each cycle:

1. Add exactly one new failing test to `CreditScoreServiceTest.java`.
2. Run the test class in the IntelliJ Terminal and capture the **RED** state (new test `[X]`,
   earlier tests `[OK]`).
3. Write/uncomment only the minimal implementation needed for that test.
4. Rerun and capture the **GREEN** state (all tests so far `[OK]`).
5. Refactor while staying green, then move to the next cycle.

Future implementation blocks remained commented out in `CreditScoreService.java` during the
earlier cycles, with comments labelling the cycle that activates each block.

### Cycle-by-cycle implementation changes

| Cycle | Test added first | RED reason | Minimal GREEN change |
|---:|---|---|---|
| 1 | `highValueLowScoreRejected` — `approve(599, 500.01, "Verified")` -> `false` | Stub threw `UnsupportedOperationException` | `return false;` |
| 2 | `verifiedLowValueMinScoreApproved` — `approve(300, 100.0, "Verified")` -> `true` | Returned `false` | `return amount <= 100.0;` (temporary fake until triangulated) |
| 3 | `lowValueBoundaryApproved` — `approve(300, 500.0, "Verified")` and `approve(850, 500.0, "Verified")` -> `true` | Amount 500 rejected by the 100 fake | `return amount <= 500.0;` |
| 4 | `scoreBelowMinThrows` — `approve(299, 100.0, "Verified")` throws exact `INVALID_SCORE` message | Returned `true` | Add `if (creditScore < 300) throw new IllegalArgumentException("Invalid credit score. Score must be between 300 and 850.");` |
| 5 | `scoreAboveMaxThrows` — `approve(851, 100.0, "Verified")` throws exact `INVALID_SCORE` message | 851 returned `true` | Guard becomes `if (creditScore < 300 \|\| creditScore > 850) throw ...` |
| 6 | `closedAccountRejected` — `approve(850, 100.0, "Closed")` -> `false` | Returned `true` | Add `if ("Closed".equals(accountStatus)) return false;` after the range check (temporary order) |
| 7 | `stateCheckBeforeRangeValidation` — `approve(999, 100.0, "Closed")` -> `false`, no exception | Range check threw before the state guard | Move the Closed guard before the range check |
| 8 | `suspendedAccountRejected` — `approve(850, 100.0, "Suspended")` -> `false` | Suspended not guarded; returned `true` | Extend state guard to `"Closed".equals(status) \|\| "Suspended".equals(status)` |
| 9 | `highValueThresholdScoreApproved` — `approve(600, 500.01, "Verified")` -> `true` | `amount <= 500.0` returned `false` | Add `if (amount > 500.0) return creditScore == 600;` (temporary exact value) |
| 10 | `highValueMaxScoreApproved` — `approve(850, 1000.0, "Verified")` -> `true` | Fake `creditScore == 600` rejected 850 | Generalize to `if (amount > 500.0) return creditScore >= 600;` |
| 11 | `highValueDenialMessageExact` — `HIGH_VALUE_DENIED` exact sentence | Constant was placeholder `"<not implemented>"` | Set exact `HIGH_VALUE_DENIED` constant |
| 12 | `invalidScoreMessageExact` — `INVALID_SCORE` exact sentence | Constant was placeholder `"<not implemented>"` | Set exact `INVALID_SCORE` constant |

After cycle 12 the implementation was refactored to the clean final class below, while the test
suite stayed unchanged.

---

## 3. Final production code

### `proj/src/CreditScoreService.java`

```java
public final class CreditScoreService {
    public static final String INVALID_SCORE =
        "Invalid credit score. Score must be between 300 and 850.";
    public static final String HIGH_VALUE_DENIED =
        "Transaction denied: Credit score below 600 threshold for high-value requests.";

    private static final int MIN_SCORE = 300;
    private static final int MAX_SCORE = 850;
    private static final double HIGH_VALUE_THRESHOLD = 500.0;
    private static final int MIN_SCORE_FOR_HIGH_VALUE = 600;

    private CreditScoreService() {}

    public static boolean approve(int creditScore, double amount, String accountStatus) {
        if (!isOperational(accountStatus)) {
            return false;
        }
        if (creditScore < MIN_SCORE || creditScore > MAX_SCORE) {
            throw new IllegalArgumentException(INVALID_SCORE);
        }
        if (amount > HIGH_VALUE_THRESHOLD && creditScore < MIN_SCORE_FOR_HIGH_VALUE) {
            return false;
        }
        return true;
    }

    private static boolean isOperational(String accountStatus) {
        return !"Closed".equals(accountStatus) && !"Suspended".equals(accountStatus);
    }
}
```

---

## 4. Final test suite

### `proj/src/CreditScoreServiceTest.java`

```java
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CreditScoreServiceTest {

    @Test
    @DisplayName("T30 high value 500.01 with score 599 is rejected")
    void highValueLowScoreRejected() {
        assertFalse(CreditScoreService.approve(599, 500.01, "Verified"));
    }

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
    @DisplayName("T24 closed account is rejected even with a perfect score")
    void closedAccountRejected() {
        assertFalse(CreditScoreService.approve(850, 100.0, "Closed"));
    }

    @Test
    @DisplayName("T26 state check runs before score validation")
    void stateCheckBeforeRangeValidation() {
        assertFalse(CreditScoreService.approve(999, 100.0, "Closed"));
    }

    @Test
    @DisplayName("T25 suspended account is rejected even with a perfect score")
    void suspendedAccountRejected() {
        assertFalse(CreditScoreService.approve(850, 100.0, "Suspended"));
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
    @DisplayName("high-value denial message matches the PDF exactly")
    void highValueDenialMessageExact() {
        assertEquals("Transaction denied: Credit score below 600 threshold for high-value requests.",
            CreditScoreService.HIGH_VALUE_DENIED);
    }

    @Test
    @DisplayName("INVALID_SCORE message constant matches the PDF exactly")
    void invalidScoreMessageExact() {
        assertEquals("Invalid credit score. Score must be between 300 and 850.",
            CreditScoreService.INVALID_SCORE);
    }
}
```

---

## 5. Terminal output display filter

`drafts/tdd-proof/strict/clean-junit.ps1`

```powershell
# Display filter: keep only per-test JUnit lines and the four test counters.
foreach ($line in $input) {
    if ($line -match 'tests (found|started|successful|failed)') {
        Write-Output $line.Trim([char[]]'[] ')
        continue
    }
    if ($line -notmatch '\[(OK|X)\]') { continue }
    $idx = $line.IndexOf('-- ')
    if ($idx -lt 0) { continue }
    $name = $line.Substring($idx + 3)
    if ($name -match '^(JUnit Platform Suite|JUnit Jupiter|JUnit Vintage|WhiteTests|State_testing|CreditScoreServiceTest) \[OK\]$') { continue }
    Write-Output $name
}
```

This only formats the standard JUnit `--details=tree` output; it does not change test results.

---

## 6. Commands

Run the 12 strict tests:

```powershell
$J = "C:\Users\Adham\orca\workspaces\01-Note-Management\software-testing-project\proj\lib\junit-platform-console-standalone-1.11.4.jar"
$O = "F:\tmp\opencode\tdd-intellij\strict\build\final-clean"
javac -encoding UTF-8 -d $O -cp $J proj\src\CreditScoreService.java proj\src\CreditScoreServiceTest.java
java -jar $J execute --class-path $O --select-class CreditScoreServiceTest `
  --details=tree --details-theme=ascii --disable-ansi-colors --disable-banner |
  & 'drafts\tdd-proof\strict\clean-junit.ps1'
```

Run the 30-test regression suite:

```powershell
$O = "F:\tmp\opencode\tdd-intellij\strict\build\final-regression"
javac -encoding UTF-8 -d $O -cp $J proj\src\BankingSystemCodePackage.java proj\src\WhiteTests.java `
  proj\src\State_testing.java proj\src\CreditScoreService.java proj\src\CreditScoreServiceTest.java
java -jar $J execute --class-path $O -c WhiteTests -c State_testing -c CreditScoreServiceTest `
  --details=tree --details-theme=ascii --disable-ansi-colors --disable-banner |
  & 'drafts\tdd-proof\strict\clean-junit.ps1'
```

---

## 7. Verification and evidence

- **Strict tests:** `12 tests found / 12 tests started / 12 tests successful / 0 tests failed`
- **Regression:** `30 tests found / 30 tests started / 30 tests successful / 0 tests failed`
  (`WhiteTests` 11 + `State_testing` 7 + `CreditScoreServiceTest` 12)
- **Final source:** `proj/src/CreditScoreService.java` matches the saved Green backup
  `F:\tmp\opencode\tdd-intellij\CreditScoreService.green.java` byte-for-byte (`fc /b`).
- **Screenshots:** `drafts/tdd-proof/strict/cycle-01` … `cycle-12` each have
  `-red-window.png`, `-red-terminal.png`, `-green-window.png`, `-green-terminal.png`, plus
  `final-green12-*` and `final-regression30-*`.
- **Report:** `drafts/tdd-proof/TDD-SUBMISSION-REPORT_SELFCONTAINED.html` embeds all 52 screenshots
  as base64 (0 external requests); `drafts/tdd-proof/TDD-SUBMISSION-REPORT.pdf` is the 57-page PDF.
- **Logs:** `drafts/tdd-proof/final-verify.txt`, `drafts/tdd-proof/selfcontained-verify.txt`,
  `drafts/tdd-proof/report-verify.txt`.
- No commits or pushes were made before this packaging step.
