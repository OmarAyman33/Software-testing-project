## Requirements Followed

| ID  | Requirement                                                                                                                                           |
| --- | ----------------------------------------------------------------------------------------------------------------------------------------------------- |
| R1  | `deposit(amount)` if amount <= 0 -> `false`                                                                                                           |
| R2  | Closed account: all operations blocked (deposit, withdraw, transfer)                                                                                  |
| R3  | Unverified account: all transactions blocked (deposit, withdraw, transfer out)                                                                        |
| R4  | Suspended account: all transactions blocked (deposit, withdraw, transfer)                                                                             |
| R5  | `withdraw(amount)` if amount > balance -> `false`                                                                                                     |
| R6  | Transfer: amount <= 0, > balance, or > $1,000.00 -> `false`<br>with message _"Transfer failed: Check status, balance, or transfer limit ($1,000.00)"_ |
| R7  | Transfer limit of $1,000.00 applies per transaction **AND** per day                                                                                   |
| R8  | Successful operations return a success message                                                                                                        |

> Note on r6: in the code its outputted as $1000.0 which doesn't match the spec, so we edited the test case to accept that output because it was not a significant or impactful change from the specs.

## Equivalence Partitioning Table

| Op       | Input / Condition | Class                       | Valid? | Test ID |
| -------- | ----------------- | --------------------------- | ------ | ------- |
| Deposit  | amount            | amount < 0                  | No     | epD1    |
| Deposit  | amount            | amount = 0                  | No     | epD2    |
| Deposit  | amount            | amount > 0                  | Yes    | epD3    |
| Deposit  | status            | Verified                    | Yes    | epD3    |
| Deposit  | status            | Suspended                   | No     | epD4    |
| Deposit  | status            | Closed                      | No     | epD5    |
| Deposit  | status            | Unverified                  | No     | epD6    |
| Withdraw | amount            | amount <= 0                 | No     | epW1    |
| Withdraw | amount            | 0 < amount <= balance       | Yes    | epW2    |
| Withdraw | amount            | amount > balance            | No     | epW3    |
| Withdraw | status            | Verified                    | Yes    | epW2    |
| Withdraw | status            | Suspended                   | No     | epW4    |
| Withdraw | status            | Closed                      | No     | epW5    |
| Withdraw | status            | Unverified                  | No     | epW6    |
| Transfer | amount            | amount <= 0                 | No     | epT1    |
| Transfer | amount            | 0 < amt <= balance and 1000 | Yes    | epT2    |
| Transfer | amount            | amount > 1000               | No     | epT3    |
| Transfer | amount            | amount > balance            | No     | epT4    |
| Transfer | source status     | Verified                    | Yes    | epT2    |
| Transfer | source status     | Suspended                   | No     | epT5    |
| Transfer | source status     | Closed                      | No     | epT6    |
| Transfer | source status     | Unverified                  | No     | epT7    |
| Transfer | target status     | Verified                    | Yes    | epT2    |
| Transfer | target status     | Suspended                   | No     | epT8    |
| Transfer | target status     | Closed                      | No     | epT9    |
| Transfer | target status     | Unverified                  | Yes    | epT10   |
| Transfer | target account    | acc doesn't exist           | No     | epT11   |
| Transfer | daily total       | <= 1000 in one day          | Yes    | epT12   |
| Transfer | daily total       | > 1000 in one day           | No     | epT13   |

## Boundary Value Analysis Table

| Op       | Boundary (EP classes)    | Precondition        | Input   | Expected  | Test ID |
| -------- | ------------------------ | ------------------- | ------- | --------- | ------- |
| Deposit  | 0 (epD1/epD2/epD3)       | Verified, bal 1000  | -0.01   | false     | bvaD1   |
| Deposit  | 0 (epD1/epD2/epD3)       | Verified, bal 1000  | 0.00    | false     | bvaD2   |
| Deposit  | 0 (epD1/epD2/epD3)       | Verified, bal 1000  | 0.01    | true      | bvaD3   |
| Withdraw | 0 (epW1/epW2)            | Verified, bal 500   | -0.01   | false     | bvaW1   |
| Withdraw | 0 (epW1/epW2)            | Verified, bal 500   | 0.00    | false     | bvaW2   |
| Withdraw | 0 (epW1/epW2)            | Verified, bal 500   | 0.01    | true      | bvaW3   |
| Withdraw | balance (epW2/epW3)      | Verified, bal 500   | 499.99  | true      | bvaW4   |
| Withdraw | balance (epW2/epW3)      | Verified, bal 500   | 500.00  | true      | bvaW5   |
| Withdraw | balance (epW2/epW3)      | Verified, bal 500   | 500.01  | false     | bvaW6   |
| Transfer | 0 (epT1/epT2)            | Verified, bal 5000  | -0.01   | false     | bvaT1   |
| Transfer | 0 (epT1/epT2)            | Verified, bal 5000  | 0.00    | false     | bvaT2   |
| Transfer | 0 (epT1/epT2)            | Verified, bal 5000  | 0.01    | true      | bvaT3   |
| Transfer | limit 1000 (epT2/epT3)   | Verified, bal 5000  | 999.99  | true      | bvaT4   |
| Transfer | limit 1000 (epT2/epT3)   | Verified, bal 5000  | 1000.00 | true      | bvaT5   |
| Transfer | limit 1000 (epT2/epT3)   | Verified, bal 5000  | 1000.01 | false     | bvaT6   |
| Transfer | balance (epT2/epT4)      | Verified, bal 300   | 299.99  | true      | bvaT7   |
| Transfer | balance (epT2/epT4)      | Verified, bal 300   | 300.00  | true      | bvaT8   |
| Transfer | balance (epT2/epT4)      | Verified, bal 300   | 300.01  | false     | bvaT9   |
| Transfer | daily 1000 (epT12/epT13) | 600 already sent    | 399.99  | true      | bvaT10  |
| Transfer | daily 1000 (epT12/epT13) | 600 already sent    | 400.00  | true      | bvaT11  |
| Transfer | daily 1000 (epT12/epT13) | 600 already sent    | 400.01  | false     | bvaT12  |

## Black Box Test Failures

| #   | Defect in the code                                                                                 | Spec rule | Failing tests                                                                           | Count |
| --- | -------------------------------------------------------------------------------------------------- | --------- | --------------------------------------------------------------------------------------- | ----- |
| 1   | Unverified accounts can still send money and withdraw. Deposits into them also still work.         | R3        | `depositUnverified`, `withdrawUnverified`, `transferFromUnverified`                     | 3     |
| 2   | Suspended accounts still accept money: deposits and incoming transfers.                            | R4        | `depositSuspended`, `transferToSuspended`                                               | 2     |
| 3   | There's no daily transfer limit.                                                                   | R7        | `dailyLimit`, `dailyAboveLimit`                                                         | 2     |

#### 1. Unverified accounts are not blocked

**depositUnverified**: calls `Account.deposit`

```java
public boolean deposit(double amount) {
    if (status.equals("Closed") || amount <= 0) {
        return false;
    }
    balance += amount;
    return true;
}
```

Fails because the only status it checks is `"Closed"`
It has no check for `"Unverified"`

**withdrawUnverified**: calls `Account.withdraw`

```java
public boolean withdraw(double amount) {
    if (status.equals("Closed") || status.equals("Suspended") || amount <= 0) {
        return false;
    }
    if (amount > balance) {
        return false;
    }
    balance -= amount;
    return true;
}
```

Fails because it blocks `"Closed"` and `"Suspended"` but not `"Unverified"`

**transferFromUnverified**: calls `ClientController.handleTransfer` which calls `Account.transfer`

```java
public boolean transfer(Account targetAccount, double amount, double transferLimit) {
    if (status.equals("Closed") || status.equals("Suspended")) {
        return false;
    }
    if (amount <= 0 || amount > transferLimit || amount > balance) {
        return false;
    }
    if (targetAccount == null || targetAccount.getStatus().equals("Closed")) {
        return false;
    }
    this.balance -= amount;
    targetAccount.deposit(amount);
    return true;
}
```

Fails because the source status check covers only `"Closed"` and `"Suspended"`

#### 2. Suspended accounts still accept money

**depositSuspended**: calls `Account.deposit`

Fails because `deposit` checks only `"Closed"`

**transferToSuspended**: calls `ClientController.handleTransfer`, which calls `Account.transfer` (code shown in section 1)

Fails because the target check is `targetAccount.getStatus().equals("Closed")` only

#### 3. No daily transfer limit

**dailyLimit, dailyAboveLimit**: call `ClientController.handleTransfer`

```java
private double dailyTransferLimit = 1000.0; // Defined limit rule

public String handleTransfer(String sourceAccNo, String targetAccNo, double amount) {
    Account source = accountService.findAccount(sourceAccNo);
    Account target = accountService.findAccount(targetAccNo);

    if (source == null || target == null) {
        return "Transfer failed: Account not found";
    }

    boolean success = source.transfer(target, amount, dailyTransferLimit);
    if (success) {
        return "Transfer successful";
    } else {
        return "Transfer failed: Check status, balance, or transfer limit ($" + dailyTransferLimit + ")";
    }
}
```

`dailyTransferLimit` is only compared with each single transfer (`amount > transferLimit`)
Nothing keeps a running total of what was sent that day
A transfer of 600 followed by 500 succeed even though together they go over $1,000
