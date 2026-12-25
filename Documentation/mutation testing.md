## Test Suite

The mutants were tested with all three suites: `WhiteTests` (11 tests), `BlackTests` (73 tests) and `State_testing` (7 tests).

### Results on the original code

78 of the 91 tests pass and 13 fail. The 13 failures are all in `BlackTests`, where the code does not match the requirements (the Black Box Doc explains each one). Because these 13 tests already fail on the original code, they are not counted when deciding whether a mutant is killed.

## Mutants

| Mutant | Method                       | Original statement                                                                        | Mutated statement                                                                | Defect represented                                                                                                   |
| ------ | ---------------------------- | ----------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------- |
| M1     | `deposit`                    | `if (status.equals("Closed") \|\| amount <= 0)`                                           | `if (status.equals("Closed") \|\| amount < 0)`                                   | Accepts a zero-value deposit                                                                                         |
| M2     | `deposit`                    | `if (status.equals("Closed") \|\| amount <= 0)`                                           | `if (amount <= 0)`                                                               | Allows deposits into closed accounts                                                                                 |
| M3     | `deposit`                    | `balance += amount;`                                                                      | `balance -= amount;`                                                             | Reduces the balance when depositing                                                                                  |
| M4     | `withdraw`                   | `if (amount > balance)`                                                                   | `if (amount >= balance)`                                                         | Rejects withdrawals equal to the balance                                                                             |
| M5     | `withdraw`                   | `if (status.equals("Closed") \|\| status.equals("Suspended") \|\| amount <= 0)`           | `if (status.equals("Closed") \|\| amount <= 0)`                                  | Allows withdrawals from suspended accounts                                                                           |
| M6     | `withdraw`                   | `balance -= amount;`                                                                      | `balance += amount;`                                                             | Increases the balance when withdrawing                                                                               |
| M7     | `deposit`                    | `if (status.equals("Closed") \|\| amount <= 0)`                                           | `if (!status.equals("Closed") \|\| amount <= 0)`                                 | Only closed accounts can deposit                                                                                     |
| M8     | `withdraw`                   | `if (status.equals("Closed") \|\| status.equals("Suspended") \|\| amount <= 0)`           | `if (status.equals("Closed") \|\| !status.equals("Suspended") \|\| amount <= 0)` | Only suspended accounts can withdraw                                                                                 |
| M9     | `withdraw`                   | `if (amount > balance)`                                                                   | `if (amount < balance)`                                                          | Rejects withdrawals below the balance and permits withdrawals above it                                               |
| M10    | `deposit`                    | `if (status.equals("Closed") \|\| amount <= 0)`                                           | `if (status.equals("Closed") \|\| amount >= 0)`                                  | Rejects zero and positive deposits and allows negative deposits                                                      |
| M11    | `withdraw`                   | `if (status.equals("Closed") \|\| status.equals("Suspended") \|\| amount <= 0)`           | `if (status.equals("Closed") \|\| status.equals("Suspended") \|\| amount < 0)`   | Allows a zero-value withdrawal                                                                                       |
| M12    | `transfer`                   | `if (status.equals("Closed") \|\| status.equals("Suspended"))`                            | `if (status.equals("Closed"))`                                                   | Allows transfers from suspended accounts                                                                             |
| M13    | `transfer`                   | `if (amount <= 0 \|\| amount > transferLimit \|\| amount > balance)`                      | `if (amount <= 0 \|\| amount >= transferLimit \|\| amount > balance)`            | Rejects transfers exactly equal to the limit                                                                         |
| M14    | `transfer`                   | `if (status.equals("Closed") \|\| status.equals("Suspended"))`                            | `if (status.equals("Suspended"))`                                                | Allows transfers from closed accounts                                                                                |
| M15    | `transfer`                   | `this.balance -= amount;`                                                                 | `this.balance += amount;`                                                        | Increases the source balance instead of decreasing it                                                                |
| M16    | `updateStatus`               | `case "Violation": if (this.status.equals("Verified")) this.status = "Suspended"; break;` | Case removed                                                                     | Never suspends a verified account after a violation                                                                  |
| M17    | `updateStatus`               | `if (this.status.equals("Suspended")) this.status = "Verified";`                          | `if (this.status.equals("Verified")) this.status = "Verified";`                  | An appeal never restores a suspended account                                                                         |
| M18    | `validateTransactionMetrics` | `if (creditScore < 600 && amount > 500.0)`                                                | `if (creditScore <= 600 && amount > 500.0)`                                      | Rejects high-value transactions for a credit score of exactly 600                                                    |
| M19    | `transfer`                   | `if (amount <= 0 \|\| amount > transferLimit \|\| amount > balance)`                      | `if (amount <= 0 \|\| amount > transferLimit \|\| amount >= balance)`            | Rejects transfers equal to the available balance                                                                     |
| M20    | `transfer`                   | `if (amount <= 0 \|\| amount > transferLimit \|\| amount > balance)`                      | `if (amount < 0 \|\| amount > transferLimit \|\| amount > balance)`              | Allows a zero-value transfer                                                                                         |
| M21    | `validateTransactionMetrics` | `if (creditScore < 600 && amount > 500.0)`                                                | `if (creditScore < 600 && amount >= 500.0)`                                      | Rejects a transaction of exactly 500 for credit scores below 600                                                     |
| M22    | `validateTransactionMetrics` | `if (status.equals("Suspended") && amount > 100.0)`                                       | `if (status.equals("Suspended") && amount < 100.0)`                              | Rejects suspended-account transactions below 100 and permits transactions above 100                                  |
| M23    | `updateStatus`               | `this.status = "Closed";`                                                                 | `if (this.status.equals("Verified")) this.status = "Closed";`                    | `AdminAction` fails to close suspended or unverified accounts                                                        |
| M24    | `transfer`                   | `if (targetAccount == null \|\| targetAccount.getStatus().equals("Closed"))`              | `if (targetAccount == null)`                                                     | A transfer to a closed account reports success and takes the money from the source, but the target never receives it |

## Results

A mutant is killed if at least one test that passes on the original code fails on the mutant. The table shows one test that kills each mutant and the input it uses; some mutants are killed by more than one test.

Transfers use a Verified target with a balance of 0 unless stated otherwise.

| Mutant | Test input                                             | Original result                   | Mutant result                    | Outcome | Killed by                             |
| ------ | ------------------------------------------------------ | --------------------------------- | -------------------------------- | ------- | ------------------------------------- |
| M1     | Verified, bal 1000, deposit 0                          | false, bal 1000                   | true, bal 1000                   | Killed  | `BlackTests.zeroDeposit`              |
| M2     | Closed, bal 1000, deposit 100                          | false, bal 1000                   | true, bal 1100                   | Killed  | `BlackTests.depositClosed`            |
| M3     | Verified, bal 1000, deposit 250                        | true, bal 1250                    | true, bal 750                    | Killed  | `BlackTests.validDeposit`             |
| M4     | Verified, bal 500, withdraw 500                        | true, bal 0                       | false, bal 500                   | Killed  | `BlackTests.withdrawAllBalance`       |
| M5     | Suspended, bal 100, withdraw 50                        | false, bal 100                    | true, bal 50                     | Killed  | `BlackTests.withdrawSuspended`        |
| M6     | Verified, bal 100, withdraw 50                         | true, bal 50                      | true, bal 150                    | Killed  | `BlackTests.validWithdraw`            |
| M7     | Closed, bal 1000, deposit 100                          | false, bal 1000                   | true, bal 1100                   | Killed  | `BlackTests.depositClosed`            |
| M8     | Suspended, bal 100, withdraw 50                        | false, bal 100                    | true, bal 50                     | Killed  | `BlackTests.withdrawSuspended`        |
| M9     | Verified, bal 100, withdraw 500                        | false, bal 100                    | true, bal -400                   | Killed  | `BlackTests.overdraft`                |
| M10    | Verified, bal 1000, deposit 250                        | true, bal 1250                    | false, bal 1000                  | Killed  | `BlackTests.validDeposit`             |
| M11    | Verified, bal 500, withdraw 0                          | false, bal 500                    | true, bal 500                    | Killed  | `BlackTests.withdrawZero`             |
| M12    | Source Suspended, bal 1000, transfer 100               | failed, source 1000, target 0     | success, source 900, target 100  | Killed  | `BlackTests.transferFromSuspended`    |
| M13    | Source Verified, bal 5000, transfer 1000               | success, source 4000, target 1000 | failed, source 5000, target 0    | Killed  | `BlackTests.transferAtLimit`          |
| M14    | Source Closed, bal 1000, transfer 100                  | failed, source 1000, target 0     | success, source 900, target 100  | Killed  | `BlackTests.transferFromClosed`       |
| M15    | Source Verified, bal 5000, transfer 500                | success, source 4500, target 500  | success, source 5500, target 500 | Killed  | `BlackTests.validTransfer`            |
| M16    | Unverified, then Verify, Violation                     | Suspended                         | Verified                         | Killed  | `State_testing.checkSuspended`        |
| M17    | Unverified, then Verify, Violation, Appeal             | Verified                          | Suspended                        | Killed  | `State_testing.checkPathB`            |
| M18    | Verified, amount 800, score 600                        | true                              | false                            | Killed  | `BlackTests.scoreAtThreshold`         |
| M19    | Source Verified, bal 300, transfer 300                 | success, source 0, target 300     | failed, source 300, target 0     | Killed  | `BlackTests.transferAllBalance`       |
| M20    | Source Verified, bal 5000, transfer 0                  | failed, source 5000, target 0     | success, source 5000, target 0   | Killed  | `BlackTests.transferZero`             |
| M21    | Verified, amount 500, score 300                        | true                              | false                            | Killed  | `BlackTests.amountAtHighValue`        |
| M22    | Suspended, amount 200, score 700                       | false                             | true                             | Killed  | `WhiteTests.metricsSuspendedHighPath` |
| M23    | Unverified, then AdminAction                           | Closed                            | Unverified                       | Killed  | `State_testing.checkPathD`            |
| M24    | Source Verified, bal 1000, target Closed, transfer 100 | failed, source 1000, target 0     | success, source 900, target 0    | Killed  | `BlackTests.transferToClosed`         |

### Equivalent mutants

None. Every mutant gives a different result from the original for at least one input in the table above, so none of them are equivalent.

## Mutation Score

Mutation Score = 100 * Killed / (Total - Equivalent) = 100 * 24 / (24 - 0) = **100%**

| Killed | Survived | Equivalent | Total | Score |
| ------ | -------- | ---------- | ----- | ----- |
| 24     | 0        | 0          | 24    | 100%  |

The score is for the three suites together: a mutant counts as killed if any suite detects it. No single suite kills every mutant:

| Suite           | Mutants killed                   | Killed |
| --------------- | -------------------------------- | ------ |
| `WhiteTests`    | M2, M3, M6, M7, M8, M9, M10, M22 | 8/24   |
| `BlackTests`    | All except M16, M17, M22, M23    | 20/24  |
| `State_testing` | M16, M17, M23                    | 3/24   |

### Why each suite misses some mutants

- `WhiteTests` covers each branch but not exact boundaries or zero amounts, has no withdrawal from a suspended account, and has no tests for `transfer` or `updateStatus`
- `BlackTests` never calls `updateStatus`, so it misses M16, M17 and M23. It misses M22 because its only suspended-account credit check uses an amount of 50, and that test already fails on the original code, so it is ignored
- `State_testing` only tests status transitions, so it misses every mutant outside `updateStatus`
