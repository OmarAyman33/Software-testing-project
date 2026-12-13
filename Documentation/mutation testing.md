
| Mutation | Code change                                                                 | Defect represented                                                                  |
| -------- | --------------------------------------------------------------------------- | ----------------------------------------------------------------------------------- |
| M1       | `amount <= 0` to `amount < 0` in `deposit`                                  | Accepts a zero-value deposit                                                        |
| M2       | Removes the closed account check from `deposit`                             | Allows deposits into closed accounts                                                |
| M3       | `balance += amount` to `balance -= amount` in `deposit`                     | Reduces the balance when depositing                                                 |
| M4       | `amount > balance` to `amount >= balance` in `withdraw`                     | Rejects withdrawals equal to the balance                                            |
| M5       | Removes the suspended-account check from `withdraw`                         | Allows withdrawals from suspended accounts                                          |
| M6       | `balance -= amount` to `balance += amount` in `withdraw`                    | Increases the balance when withdrawing                                              |
| M7       | `status.equals("Closed")` to `!status.equals("Closed")` in `deposit`        | Inverts closed-account deposit behavior                                             |
| M8       | `status.equals("Suspended")` to `!status.equals("Suspended")` in `withdraw` | Inverts suspended-account withdrawal behavior                                       |
| M9       | `amount > balance` to `amount < balance` in `withdraw`                      | Rejects withdrawals below the balance and permits withdrawals above it              |
| M10      | `amount <= 0` to `amount >= 0` in `deposit`                                 | Rejects zero and positive deposits while allowing negative deposits                 |
| M11      | `amount <= 0` to `amount < 0` in `withdraw`                                 | Allows a zero-value withdrawal                                                      |
| M12      | Removes the suspended check from `transfer`                                 | Allows transfers from suspended accounts                                            |
| M13      | `amount > transferLimit` to `amount >= transferLimit`                       | Rejects transfers exactly equal to the limit                                        |
| M14      | Removes the closed-account check from `transfer`                            | Allows transfers from closed accounts                                               |
| M15      | `this.balance -= amount` to `this.balance += amount` in `transfer`          | Increases the source balance instead of decreasing it                               |
| M16      | Removes the `"Violation"` status-transition case                            | Never suspends a verified account after a violation                                 |
| M17      | Changes the appeal condition from `Suspended` to `Verified`                 | A verified account performs a no-op instead of restoring a suspended account        |
| M18      | `creditScore < 600` to `creditScore <= 600`                                 | Rejects transactions for a credit score of exactly 600                              |
| M19      | `amount > balance` to `amount >= balance` in `transfer`                     | Rejects transfers equal to the available balance                                    |
| M20      | `amount <= 0` to `amount < 0` in `transfer`                                 | Allows a zero-value transfer                                                        |
| M21      | `amount > 500.0` to `amount >= 500.0` in metrics validation                 | Rejects a transaction of exactly 500 for low-credit-score accounts                  |
| M22      | `amount > 100.0` to `amount < 100.0` in metrics validation                  | Rejects suspended-account transactions below 100 and permits transactions above 100 |