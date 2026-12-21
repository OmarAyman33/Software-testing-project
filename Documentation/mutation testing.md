## Test Suite

The mutants were tested with all three suites: `WhiteTests` (11 tests), `BlackTests` (73 tests) and `State_testing` (7 tests)

### Results on the original code

78 of the 91 tests pass and 13 fail. The 13 failures are all in `BlackTests`, where the code does not match the requirements 
Because these 13 tests already fail on the original code, they are not counted when deciding whether a mutant is killed.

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

A mutant is killed if at least one test that passes on the original code fails on the mutant. Each suite has its own table. For a killed mutant, the table shows one input from that suite that detects it; some mutants are detected by more than one.

Transfers use a Verified target with a balance of 0 unless stated otherwise.

### White-box tests (`WhiteTests`)

| Mutant | Test input                       | Original result | Mutant result   | Outcome  |
| ------ | -------------------------------- | --------------- | --------------- | -------- |
| M1     | No test in this suite detects it | -               | -               | Survived |
| M2     | Closed, bal 1000, deposit 100    | false, bal 1000 | true, bal 1100  | Killed   |
| M3     | Verified, bal 1000, deposit 100  | true, bal 1100  | true, bal 900   | Killed   |
| M4     | No test in this suite detects it | -               | -               | Survived |
| M5     | No test in this suite detects it | -               | -               | Survived |
| M6     | Verified, bal 500, withdraw 200  | true, bal 300   | true, bal 700   | Killed   |
| M7     | Closed, bal 1000, deposit 100    | false, bal 1000 | true, bal 1100  | Killed   |
| M8     | Verified, bal 500, withdraw 200  | true, bal 300   | false, bal 500  | Killed   |
| M9     | Verified, bal 500, withdraw 600  | false, bal 500  | true, bal -100  | Killed   |
| M10    | Verified, bal 1000, deposit 100  | true, bal 1100  | false, bal 1000 | Killed   |
| M11    | No test in this suite detects it | -               | -               | Survived |
| M12    | No test in this suite detects it | -               | -               | Survived |
| M13    | No test in this suite detects it | -               | -               | Survived |
| M14    | No test in this suite detects it | -               | -               | Survived |
| M15    | No test in this suite detects it | -               | -               | Survived |
| M16    | No test in this suite detects it | -               | -               | Survived |
| M17    | No test in this suite detects it | -               | -               | Survived |
| M18    | No test in this suite detects it | -               | -               | Survived |
| M19    | No test in this suite detects it | -               | -               | Survived |
| M20    | No test in this suite detects it | -               | -               | Survived |
| M21    | No test in this suite detects it | -               | -               | Survived |
| M22    | Suspended, amount 200, score 700 | false           | true            | Killed   |
| M23    | No test in this suite detects it | -               | -               | Survived |
| M24    | No test in this suite detects it | -               | -               | Survived |

### Black-box tests (`BlackTests`)

| Mutant | Test input                                             | Original result                   | Mutant result                    | Outcome  |
| ------ | ------------------------------------------------------ | --------------------------------- | -------------------------------- | -------- |
| M1     | Verified, bal 1000, deposit 0                          | false, bal 1000                   | true, bal 1000                   | Killed   |
| M2     | Closed, bal 1000, deposit 100                          | false, bal 1000                   | true, bal 1100                   | Killed   |
| M3     | Verified, bal 1000, deposit 250                        | true, bal 1250                    | true, bal 750                    | Killed   |
| M4     | Verified, bal 500, withdraw 500                        | true, bal 0                       | false, bal 500                   | Killed   |
| M5     | Suspended, bal 100, withdraw 50                        | false, bal 100                    | true, bal 50                     | Killed   |
| M6     | Verified, bal 100, withdraw 50                         | true, bal 50                      | true, bal 150                    | Killed   |
| M7     | Closed, bal 1000, deposit 100                          | false, bal 1000                   | true, bal 1100                   | Killed   |
| M8     | Suspended, bal 100, withdraw 50                        | false, bal 100                    | true, bal 50                     | Killed   |
| M9     | Verified, bal 100, withdraw 500                        | false, bal 100                    | true, bal -400                   | Killed   |
| M10    | Verified, bal 1000, deposit 250                        | true, bal 1250                    | false, bal 1000                  | Killed   |
| M11    | Verified, bal 500, withdraw 0                          | false, bal 500                    | true, bal 500                    | Killed   |
| M12    | Source Suspended, bal 1000, transfer 100               | failed, source 1000, target 0     | success, source 900, target 100  | Killed   |
| M13    | Source Verified, bal 5000, transfer 1000               | success, source 4000, target 1000 | failed, source 5000, target 0    | Killed   |
| M14    | Source Closed, bal 1000, transfer 100                  | failed, source 1000, target 0     | success, source 900, target 100  | Killed   |
| M15    | Source Verified, bal 5000, transfer 500                | success, source 4500, target 500  | success, source 5500, target 500 | Killed   |
| M16    | No test in this suite detects it                       | -                                 | -                                | Survived |
| M17    | No test in this suite detects it                       | -                                 | -                                | Survived |
| M18    | Verified, amount 800, score 600                        | true                              | false                            | Killed   |
| M19    | Source Verified, bal 300, transfer 300                 | success, source 0, target 300     | failed, source 300, target 0     | Killed   |
| M20    | Source Verified, bal 5000, transfer 0                  | failed, source 5000, target 0     | success, source 5000, target 0   | Killed   |
| M21    | Verified, amount 500, score 300                        | true                              | false                            | Killed   |
| M22    | No test in this suite detects it                       | -                                 | -                                | Survived |
| M23    | No test in this suite detects it                       | -                                 | -                                | Survived |
| M24    | Source Verified, bal 1000, target Closed, transfer 100 | failed, source 1000, target 0     | success, source 900, target 0    | Killed   |

### State-based tests (`State_testing`)

| Mutant | Test input                                 | Original result | Mutant result | Outcome  |
| ------ | ------------------------------------------ | --------------- | ------------- | -------- |
| M1     | No test in this suite detects it           | -               | -             | Survived |
| M2     | No test in this suite detects it           | -               | -             | Survived |
| M3     | No test in this suite detects it           | -               | -             | Survived |
| M4     | No test in this suite detects it           | -               | -             | Survived |
| M5     | No test in this suite detects it           | -               | -             | Survived |
| M6     | No test in this suite detects it           | -               | -             | Survived |
| M7     | No test in this suite detects it           | -               | -             | Survived |
| M8     | No test in this suite detects it           | -               | -             | Survived |
| M9     | No test in this suite detects it           | -               | -             | Survived |
| M10    | No test in this suite detects it           | -               | -             | Survived |
| M11    | No test in this suite detects it           | -               | -             | Survived |
| M12    | No test in this suite detects it           | -               | -             | Survived |
| M13    | No test in this suite detects it           | -               | -             | Survived |
| M14    | No test in this suite detects it           | -               | -             | Survived |
| M15    | No test in this suite detects it           | -               | -             | Survived |
| M16    | Unverified, then Verify, Violation         | Suspended       | Verified      | Killed   |
| M17    | Unverified, then Verify, Violation, Appeal | Verified        | Suspended     | Killed   |
| M18    | No test in this suite detects it           | -               | -             | Survived |
| M19    | No test in this suite detects it           | -               | -             | Survived |
| M20    | No test in this suite detects it           | -               | -             | Survived |
| M21    | No test in this suite detects it           | -               | -             | Survived |
| M22    | No test in this suite detects it           | -               | -             | Survived |
| M23    | Unverified, then AdminAction               | Closed          | Unverified    | Killed   |
| M24    | No test in this suite detects it           | -               | -             | Survived |

### Equivalent mutants

None. Every mutant gives a different result from the original for at least one input in the tables above, so none of them are equivalent.

## Mutation Score

Mutation Score = 100 * Killed / (Total - Equivalent)

The score is calculated for each test suite on its own. There are 24 mutants and none are equivalent, so the denominator is 24 for every suite.

| Suite           | Killed | Survived | Equivalent | Calculation         | Score     |
| --------------- | ------ | -------- | ---------- | ------------------- | --------- |
| `WhiteTests`    | 8      | 16       | 0          | 100 * 8 / (24 - 0)  | **33.3%** |
| `BlackTests`    | 20     | 4        | 0          | 100 * 20 / (24 - 0) | **83.3%** |
| `State_testing` | 3      | 21       | 0          | 100 * 3 / (24 - 0)  | **12.5%** |

### Why mutants survive

- `WhiteTests` covers branches but not exact boundaries, has no withdrawal from a suspended account, and has no tests for `transfer` or `updateStatus`
- `BlackTests` never calls `updateStatus`, so M16, M17 and M23 survive. M22 survives because it has no passing test that catches the suspended-account amount check
- `State_testing` only tests status transitions, so every mutant outside `updateStatus` survives
