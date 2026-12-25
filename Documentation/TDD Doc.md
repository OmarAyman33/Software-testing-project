## Requirements Followed

| ID  | Requirement                                                                                                                                                                         |
| --- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| R9  | Account state: `"Closed"` or `"Suspended"` -> `false` immediately, regardless of credit score.                                                                                      |
| R10 | Score range: valid is `300 <= creditScore <= 850`; outside the range -> `IllegalArgumentException` with message _"Invalid credit score. Score must be between 300 and 850."_        |
| R11 | Threshold: `amount <= 500.00` -> `true` for any valid score (`Verified`); `amount > 500.00` -> `true` if `creditScore >= 600`, `false` if `creditScore < 600` with message _"Transaction denied: Credit score below 600 threshold for high-value requests."_ |
| R12 | Status guard is a fail-closed allowlist: only `"Verified"` is operational; `"Closed"`, `"Suspended"`, `"Unverified"`, `null` and malformed statuses return `false`.                 |
| R13 | Exact public message constants: `INVALID_SCORE` and `HIGH_VALUE_DENIED`. `getLastMessage()` exposes the high-value denial message for the last `approve()` call.                    |

> R9–R11 come from Section 7 (TDD Feature: Client Credit Score Check). R12 follows Section 3 (Unverified has no transaction permission) and Rule 3 ("if the account is Verified"). R13 covers the exact messages required by Rule 2, Rule 3 and the project PDF.

## approve() CFG

```mermaid
flowchart TD
    N1([1 start]) --> N2{"2 s1: status Verified?"}
    N2 -- false --> N3[3 return false]
    N2 -- true --> N4{"4 r1: creditScore < 300 OR creditScore > 850?"}
    N4 -- true --> N5[5 throw IllegalArgumentException INVALID_SCORE]
    N4 -- false --> N6{"6 a1: amount not finite OR amount <= 0?"}
    N6 -- true --> N7[7 return false]
    N6 -- false --> N8{"8 h1: amount > 500 AND creditScore < 600?"}
    N8 -- true --> N9[9 lastMessage = HIGH_VALUE_DENIED, return false]
    N8 -- false --> N10[10 return true]
    N3 --> E([end])
    N5 --> E
    N7 --> E
    N9 --> E
    N10 --> E
```

## Black-Box Test Cases (7)

These cases are written from the requirements and check required behavior through the public API only.

| # | ID  | Test method                         | Account status                           | Amount | Score        | Expected       | Rule |
| - | --- | ----------------------------------- | ---------------------------------------- | ------ | ------------ | -------------- | ---- |
| 1 | T24 | `verifiedLowValueMinScoreApproved`  | Verified                                 | 100.0  | 300          | `true`         | R11  |
| 2 | T25 | `suspendedAccountRejected`          | Suspended                                | 100.0  | 850          | `false`        | R9   |
| 3 | T29 | `lowValueBoundaryApproved`          | Verified                                 | 500.0  | 300 and 850  | `true` for both | R11 |
| 4 | T31 | `highValueThresholdScoreApproved`   | Verified                                 | 500.01 | 600          | `true`         | R11  |
| 5 | T32 | `highValueMaxScoreApproved`         | Verified                                 | 1000.0 | 850          | `true`         | R11  |
| 6 | T33 | `closedAccountRejected`             | Closed                                   | 100.0  | 850          | `false`        | R9   |
| 7 | —   | `onlyVerifiedAccountIsOperational` | Unverified / `null` / `""` / `"closed"` | 100.0  | 700          | `false` for all | R12 |

## White-Box Test Cases (4)

These cases target specific CFG branches, exception paths, message side effects, and validation order.

| # | ID  | Test method                       | Account status | Amount | Score | Branch / path tested                                                   | Expected                                                   | Rule       |
| - | --- | --------------------------------- | -------------- | ------ | ----- | ---------------------------------------------------------------------- | ---------------------------------------------------------- | ---------- |
| 1 | T27 | `scoreBelowMinThrows`             | Verified       | 100.0  | 299   | score `< 300` true: `1 → 2 → 4 → 5`                                    | throws `IllegalArgumentException` with exact message       | R10        |
| 2 | T28 | `scoreAboveMaxThrows`             | Verified       | 100.0  | 851   | score `> 850` true: `1 → 2 → 4 → 5`                                    | throws `IllegalArgumentException` with exact message       | R10        |
| 3 | T30 | `highValueLowScoreRejected`       | Verified       | 500.01 | 599   | amount `> 500` and score `< 600` true: `1 → 2 → 4 → 6 → 8 → 9`         | `false` and `getLastMessage()` equals the exact denial text | R11, R13   |
| 4 | T26 | `stateCheckBeforeRangeValidation` | Closed         | 100.0  | 999   | status not `Verified`: `1 → 2 → 3` (returns before range check)        | `false`, no exception                                      | R9, R12    |

> The split is by primary test purpose: the 7 black-box cases check required business behavior; the 4 white-box cases explicitly target implementation branches, path order, or side effects. Several black-box cases also traverse branches, so the two groups are a documentation split, not mutually exclusive test techniques.
>
> The invalid-amount branch (`1 → 2 → 4 → 6 → 7`) is implemented but has no test in the final 11-test presentation suite because the optional zero/NaN amount test was removed.

## TDD Cycle Log

| Cycle | Test added first                     | RED (before implementation)                                             | Minimal GREEN change                                                  | Result |
| ----- | ------------------------------------ | ----------------------------------------------------------------------- | --------------------------------------------------------------------- | ------ |
| 1     | `highValueLowScoreRejected`          | Stub throws `UnsupportedOperationException`                             | `return false;`                                                       | 1/1    |
| 2     | `verifiedLowValueMinScoreApproved`   | Returns `false`                                                         | `return amount <= 100.0;` (temporary fake)                            | 2/2    |
| 3     | `lowValueBoundaryApproved`           | Fake `100.0` rejects `500.0`                                            | `return amount <= 500.0;`                                             | 3/3    |
| 4     | `scoreBelowMinThrows`                | Returns `true` instead of throwing                                      | Add `if (creditScore < 300) throw new IllegalArgumentException(...)`   | 4/4    |
| 5     | `scoreAboveMaxThrows`                | `851` returns `true`                                                    | Extend guard to `creditScore < 300 \|\| creditScore > 850`             | 5/5    |
| 6     | `closedAccountRejected`              | No state guard; returns `true`                                          | Add Closed guard after range check (temporary order)                   | 6/6    |
| 7     | `stateCheckBeforeRangeValidation`    | Range check throws before the state guard                               | Move Closed guard before range check                                   | 7/7    |
| 8     | `suspendedAccountRejected`           | Only Closed guarded; Suspended returns `true`                           | Extend guard to Closed OR Suspended                                    | 8/8    |
| 9     | `highValueThresholdScoreApproved`    | `amount <= 500.0` rejects `500.01`                                      | `if (amount > 500.0) return creditScore == 600;` (temporary fake)      | 9/9    |
| 10    | `highValueMaxScoreApproved`          | Fake `creditScore == 600` rejects `850`                                 | Generalize to `if (amount > 500.0) return creditScore >= 600;`         | 10/10  |
| Review | `onlyVerifiedAccountIsOperational`   | Denylist allows `"Unverified"`, `null`, `""`, `"closed"`                | `return "Verified".equals(accountStatus);`                             | 11/11  |
| Review | T30 message assertion                | `HIGH_VALUE_DENIED` was never used by `approve()`                       | Add `lastMessage`/`getLastMessage()`, set on high-value denial, reset at start of `approve()` | 11/11  |

> During development, two optional tests (constant-only and zero/NaN amount checks) were added then removed to keep the final presentation suite at 11 tests. The T24 duplicate label was renamed to T33.

## Thought Process

- Started from the specification instead of the code: listed the state guard (R9), score range (R10), threshold rules (R11), and exact message strings.
- Identified boundaries before writing tests: `299/300`, `850/851`, `500.00/500.01`, `599/600`, and status values `Verified`, `Closed`, `Suspended`, `Unverified`.
- Built the implementation one failing test at a time: Red (new test fails for the expected reason), Green (only enough code to pass), then reran the whole class before the next test.
- Used temporary fakes and triangulation where one example was too weak: `amount <= 100.0` was forced to `500.0` by the boundary test; `creditScore == 600` was forced to `>= 600` by the 850 test.
- The guard-order bug showed the value of a specific test: adding the Closed guard after the range check passed `closedAccountRejected` but failed `stateCheckBeforeRangeValidation` with `999, "Closed"`, forcing the state guard above the range check.
- Review found three gaps the original tests missed: `HIGH_VALUE_DENIED` was dead code, the status check was a denylist that allowed `"Unverified"`/`null`, and the suite had a duplicate `T24` label. Fixed them and tightened the tests.
- Refactored names/constants after Green while keeping the suite green, then ran regression (`WhiteTests` + `State_testing`) to confirm nothing else broke.

## Learning Points

- **Tests are the executable specification.** Watching a test fail first proves it actually checks the behavior; a test that passes immediately proves nothing.
- **Take the smallest step.** One failing test, one minimal code change, one full rerun. Temporary fakes are acceptable when the next test triangulates the real rule.
- **Boundaries find real bugs.** `500.00/500.01`, `599/600`, `299/300`, and `850/851` catch off-by-one mistakes directly.
- **Guard order is behavior.** Having both checks is not enough; `999, "Closed"` proves the state check runs before range validation.
- **Fail closed with allowlists.** `"Verified".equals(accountStatus)` is simpler and safer than blocking only `"Closed"` and `"Suspended"`, which accidentally approved `"Unverified"`, `null`, `""`, and `"closed"`.
- **A constant is not behavior.** Testing `HIGH_VALUE_DENIED`'s string alone let the denial path ignore it; asserting `getLastMessage()` in T30 ties the message to real rejection behavior.
- **Review tests too.** Duplicate IDs and redundant edge/constant tests obscure the spec; removing them made the 11-test suite clearer for presentation.
- **Refactor and regression are part of TDD.** Clean constants/helpers and the existing `WhiteTests`/`State_testing` suites stayed green, proving the change did not break other modules.
