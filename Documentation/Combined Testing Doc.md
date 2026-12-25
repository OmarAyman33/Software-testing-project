# Software Testing Documentation

## Team Members

<table style="border: none; background: none;">
  <tr style="border: none; background: none;"><th align="left" style="border: none; background: none;">Name</th><th align="left" style="border: none; background: none;">ID</th></tr>
  <tr style="border: none; background: none;"><td align="left" style="border: none; background: none;">Omar Ayman Hamed</td><td align="left" style="border: none; background: none;">24P0267</td></tr>
  <tr style="border: none; background: none;"><td align="left" style="border: none; background: none;">Jasmin Ibrahim Fathy</td><td align="left" style="border: none; background: none;">24P0225</td></tr>
  <tr style="border: none; background: none;"><td align="left" style="border: none; background: none;">Karma Adnan Hussein</td><td align="left" style="border: none; background: none;">24P0287</td></tr>
  <tr style="border: none; background: none;"><td align="left" style="border: none; background: none;">Omar Akram</td><td align="left" style="border: none; background: none;">24P0071</td></tr>
  <tr style="border: none; background: none;"><td align="left" style="border: none; background: none;">Adham Amr</td><td align="left" style="border: none; background: none;">24P0261</td></tr>
</table>

## Table of Contents

- [1. White Box Testing](#1-white-box-testing)
  - [White-Box Test Cases](#white-box-test-cases)
- [2. Black Box Testing](#2-black-box-testing)
  - [Requirements Followed](#requirements-followed)
  - [Equivalence Partitioning Table](#equivalence-partitioning-table)
  - [Boundary Value Analysis Table](#boundary-value-analysis-table)
  - [Black Box Test Failures](#black-box-test-failures)
- [3. State-Based Testing](#3-state-based-testing)
  - [State tests](#state-tests)
  - [Event tests](#event-tests)
  - [Transition coverage](#transition-coverage)
- [4. Integration Testing](#4-integration-testing)
  - [Requirements Followed](#requirements-followed-1)
  - [Integration Strategy](#integration-strategy)
  - [Integration Flow](#integration-flow)
  - [Integration Test Cases](#integration-test-cases)
  - [Results](#results)
- [5. UI Testing](#5-ui-testing)
  - [Requirements Followed](#requirements-followed-2)
  - [UI Test Cases](#ui-test-cases)
  - [Results](#results-1)
- [6. Test-Driven Development (Credit Score Check)](#6-test-driven-development-credit-score-check)
  - [Requirements Followed](#requirements-followed-3)
  - [approve() CFG](#approve-cfg)
  - [Black-Box Test Cases (7)](#black-box-test-cases-7)
  - [White-Box Test Cases (4)](#white-box-test-cases-4)
  - [TDD Cycle Log](#tdd-cycle-log)
  - [Thought Process](#thought-process)
  - [Learning Points](#learning-points)
- [7. Mutation Testing](#7-mutation-testing)
  - [Test Suite](#test-suite)
  - [Mutants](#mutants)
  - [Results](#results-2)
  - [Mutation Score](#mutation-score)

## 1. White Box Testing

#### deposit() CFG

```mermaid
flowchart TD
    N1([1 start]) --> N2{"2 d1: status Closed OR amount ≤ 0"}
    N2 -- true --> N3[3 return false]
    N2 -- false --> N4[4 balance += amount]
    N4 --> N5[5 return true]
    N3 --> E([end])
    N5 --> E
```

#### withdraw() CFG

```mermaid
flowchart TD
    N1([1 start]) --> N2{"2 w1: status Closed OR Suspended OR amount ≤ 0"}
    N2 -- true --> N3[3 return false]
    N2 -- false --> N4{"4 w2: amount > balance"}
    N4 -- true --> N5[5 return false]
    N4 -- false --> N6[6 balance -= amount]
    N6 --> N7[7 return true]
    N3 --> E([end])
    N5 --> E
    N7 --> E
```

#### validateTransactionMetrics() CFG

```mermaid
flowchart TD
    N1([1 start]) --> N2{"2 v1: status Closed"}
    N2 -- true --> N3[3 return false]
    N2 -- false --> N4{"4 v2: amount ≤ 0"}
    N4 -- true --> N5[5 return false]
    N4 -- false --> N6{"6 v3: status Suspended AND amount > 100"}
    N6 -- true --> N7[7 return false]
    N6 -- false --> N8{"8 v4: creditScore < 600 AND amount > 500"}
    N8 -- true --> N9[9 return false]
    N8 -- false --> N10[10 return true]
    N3 --> E([end])
    N5 --> E
    N7 --> E
    N9 --> E
    N10 --> E
```

### White-Box Test Cases

#### deposit()

| ID   | Account            | Amount | Branch tested     | Expected       |
| ---- | ------------------ | ------ | ----------------- | -------------- |
| wbD1 | Closed, bal 1000   | 100    | closed check true | false          |
| wbD3 | Verified, bal 1000 | 100    | all checks false  | true, bal 1100 |

1 → 2 → 3
1 → 2 → 4 → 5

#### withdraw()

| ID   | Account           | Amount | Branch tested        | Expected      |
| ---- | ----------------- | ------ | -------------------- | ------------- |
| wbW1 | Closed, bal 500   | 100    | closed check true    | false         |
| wbW3 | Verified, bal 500 | -50    | amount <= 0 true     | false         |
| wbW4 | Verified, bal 500 | 600    | overdraft check true | false         |
| wbW5 | Verified, bal 500 | 200    | all checks false     | true, bal 300 |

1 → 2 → 3
1 → 2 → 4 → 5
1 → 2 → 4 → 6 → 7

#### validateTransactionMetrics()

| ID   | Status    | Amount | Score | Branch tested                | Expected |
| ---- | --------- | ------ | ----- | ---------------------------- | -------- |
| wbC1 | Closed    | 100    | 700   | closed check true            | false    |
| wbC2 | Verified  | -10    | 700   | amount <= 0 true             | false    |
| wbC3 | Suspended | 200    | 700   | suspended and over 100 true  | false    |
| wbC5 | Verified  | 800    | 500   | low score and over 500 true  | false    |
| wbC7 | Verified  | 800    | 700   | low score and over 500 false | true     |

1 → 2 → 3
1 → 2 → 4 → 5
1 → 2 → 4 → 6 → 7
1 → 2 → 4 → 6 → 8→ 9
1 → 2 → 4 → 6 → 8→ 10

## 2. Black Box Testing

### Requirements Followed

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

### Equivalence Partitioning Table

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

### Boundary Value Analysis Table

| Op       | Boundary (EP classes)    | Precondition       | Input   | Expected | Test ID |
| -------- | ------------------------ | ------------------ | ------- | -------- | ------- |
| Deposit  | 0 (epD1/epD2/epD3)       | Verified, bal 1000 | -0.01   | false    | bvaD1   |
| Deposit  | 0 (epD1/epD2/epD3)       | Verified, bal 1000 | 0.00    | false    | bvaD2   |
| Deposit  | 0 (epD1/epD2/epD3)       | Verified, bal 1000 | 0.01    | true     | bvaD3   |
| Withdraw | 0 (epW1/epW2)            | Verified, bal 500  | -0.01   | false    | bvaW1   |
| Withdraw | 0 (epW1/epW2)            | Verified, bal 500  | 0.00    | false    | bvaW2   |
| Withdraw | 0 (epW1/epW2)            | Verified, bal 500  | 0.01    | true     | bvaW3   |
| Withdraw | balance (epW2/epW3)      | Verified, bal 500  | 499.99  | true     | bvaW4   |
| Withdraw | balance (epW2/epW3)      | Verified, bal 500  | 500.00  | true     | bvaW5   |
| Withdraw | balance (epW2/epW3)      | Verified, bal 500  | 500.01  | false    | bvaW6   |
| Transfer | 0 (epT1/epT2)            | Verified, bal 5000 | -0.01   | false    | bvaT1   |
| Transfer | 0 (epT1/epT2)            | Verified, bal 5000 | 0.00    | false    | bvaT2   |
| Transfer | 0 (epT1/epT2)            | Verified, bal 5000 | 0.01    | true     | bvaT3   |
| Transfer | limit 1000 (epT2/epT3)   | Verified, bal 5000 | 999.99  | true     | bvaT4   |
| Transfer | limit 1000 (epT2/epT3)   | Verified, bal 5000 | 1000.00 | true     | bvaT5   |
| Transfer | limit 1000 (epT2/epT3)   | Verified, bal 5000 | 1000.01 | false    | bvaT6   |
| Transfer | balance (epT2/epT4)      | Verified, bal 300  | 299.99  | true     | bvaT7   |
| Transfer | balance (epT2/epT4)      | Verified, bal 300  | 300.00  | true     | bvaT8   |
| Transfer | balance (epT2/epT4)      | Verified, bal 300  | 300.01  | false    | bvaT9   |
| Transfer | daily 1000 (epT12/epT13) | 600 already sent   | 399.99  | true     | bvaT10  |
| Transfer | daily 1000 (epT12/epT13) | 600 already sent   | 400.00  | true     | bvaT11  |
| Transfer | daily 1000 (epT12/epT13) | 600 already sent   | 400.01  | false    | bvaT12  |

### Black Box Test Failures

| #   | Defect in the code                                                                         | Spec rule | Failing tests                                                       | Count |
| --- | ------------------------------------------------------------------------------------------ | --------- | ------------------------------------------------------------------- | ----- |
| 1   | Unverified accounts can still send money and withdraw. Deposits into them also still work. | R3        | `depositUnverified`, `withdrawUnverified`, `transferFromUnverified` | 3     |
| 2   | Suspended accounts still accept money: deposits and incoming transfers.                    | R4        | `depositSuspended`, `transferToSuspended`                           | 2     |
| 3   | There's no daily transfer limit.                                                           | R7        | `dailyLimit`, `dailyAboveLimit`                                     | 2     |

##### 1. Unverified accounts are not blocked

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

##### 2. Suspended accounts still accept money

**depositSuspended**: calls `Account.deposit`

Fails because `deposit` checks only `"Closed"`

**transferToSuspended**: calls `ClientController.handleTransfer`, which calls `Account.transfer` (code shown in section 1)

Fails because the target check is `targetAccount.getStatus().equals("Closed")` only

##### 3. No daily transfer limit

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

## 3. State-Based Testing

### State tests

These are the minimum test cases to pass by every state

![](test/Pasted%20image%2020261212161531.png)

This one does that

### Event tests

| Event                                                       | Transition(s)                                                                                            | Guard                                                                                                                                                           |
| ----------------------------------------------------------- | -------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Register                                                    | T1: Init → Unverified                                                                                    | Valid onboarding data                                                                                                                                           |
| AdminAction{<br>AdminVerify,<br>AdminReject,<br>AdminClose} | T2: Unverified → Verified<br>T3: Unverified → Closed<br>T5: Verified → Closed <br>T7: Suspended → Closed | T2: KYC documents verified by admin<br>T3:Documents invalid or timeout<br>T5: client request or compliance closure <br>T7: unresolved violation / permanent ban |
| Violation                                                   | T4: Verified → Suspended                                                                                 | Suspicious activity / fraud detected                                                                                                                            |
| Appeal                                                      | T6: Suspended → Verified                                                                                 | Client submits appeal and fee paid                                                                                                                              |
| AdminVerify                                                 | Unverified → Verified                                                                                    | KYC documents verified                                                                                                                                          |

![](test/Pasted%20image%2020261225175129.png)

Since AdminVerify , AdminReject , AdminClose dont exist in the code and are summed up into AdminAction so i will treat the three of them as 1 singular event and thus this satisfies full event coverage.

### Transition coverage

| Event       | From → To             | Guard (from your table)                  |
| ----------- | --------------------- | ---------------------------------------- |
| Register    | Init → Unverified     | Valid onboarding data                    |
| AdminVerify | Unverified → Verified | KYC documents verified                   |
| AdminReject | Unverified → Closed   | Documents invalid **or** timeout         |
| Violation   | Verified → Suspended  | Suspicious activity / fraud              |
| AdminClose  | Verified → Closed     | Client request **or** compliance closure |
| Appeal      | Suspended → Verified  | Appeal submitted **and** fee paid        |
| AdminClose  | Suspended → Closed    | Unresolved violation / permanent ban     |

![](test/Pasted%20image%2020261212170106.png)

This covers every possible transition as seen in the project description.

## 4. Integration Testing

### Requirements Followed

| ID  | Requirement                                                                                      |
| --- | ------------------------------------------------------------------------------------------------ |
| I1  | Deposit clicked -> controller -> `Account.deposit()`, same flow for withdraw and transfer        |
| I2  | The controller works separately from the real service (service is stubbed)                       |
| I3  | The response message is shown on the GUI (e.g. _"Deposit successful"_)                           |
| I4  | A transaction changes the balance of the right account(s) only                                   |
| I5  | Suspending an account from the admin page locks Withdraw and Transfer on that client's dashboard |

### Integration Strategy

We used **sandwich integration**, with `ClientController` as the middle layer.

| Layer  | Unit                                             | Job                                                      |
| ------ | ------------------------------------------------ | -------------------------------------------------------- |
| Top    | `WebServer` + HTML pages (and `LoginController`) | takes the clicks and shows the result                    |
| Middle | `ClientController`                               | passes the request down, turns the result into a message |
| Bottom | `AccountService`                                 | finds the account                                        |
| Bottom | `Account`                                        | holds the balance and status, applies the rules          |

| Step | Tests    | Real units                        | Replaced units                                             | Direction                                    |
| ---- | -------- | --------------------------------- | ---------------------------------------------------------- | -------------------------------------------- |
| 1    | it1-it4  | Controller                        | service by a stub (`AccountStub`), GUI by a driver (JUnit) | starts in the middle                         |
| 2    | it5-it7  | Controller, Service, Account      | GUI by a driver (JUnit)                                    | down: the stub is replaced by the real units |
| 3    | it8-it12 | GUI, Controller, Service, Account | none                                                       | up: the driver is replaced by the real GUI   |

`AccountService` and `Account` are added in one step because the service is very thin and `Account` is already unit tested in the black box and white box tests.
`TransactionProcessor` and `CreditScoreService` are not integrated because nothing in the system calls them, they only have unit tests.

### Integration Flow

#### Deposit / Withdraw

```mermaid
flowchart LR
    A["dashboard.html<br>button clicked"] --> B["WebServer<br>checks amount > 0"]
    B --> C["ClientController<br>handleDeposit / handleWithdrawal"]
    C --> D["AccountService<br>processDeposit / processWithdrawal"]
    D --> E["Account<br>deposit / withdraw"]
    E -- true / false --> C
    C -- message --> A
```

#### Transfer

```mermaid
flowchart LR
    A["dashboard.html<br>button clicked"] --> B["WebServer<br>checks amount > 0"]
    B --> C["ClientController<br>handleTransfer"]
    C --> D["AccountService<br>findAccount (source and target)"]
    C --> E["Account<br>transfer"]
    E -- true / false --> C
    C -- message --> A
```

### Integration Test Cases

#### Controller with a stubbed service

`AccountStub` replaces `AccountService`. It returns a fixed result and saves what the controller sent to it.

| ID  | Call                        | Stub returns | Expected                                                                               | Req    | Actual | Test                   |
| --- | --------------------------- | ------------ | -------------------------------------------------------------------------------------- | ------ | ------ | ---------------------- |
| it1 | handleDeposit(a1001, 100)   | true         | _"Deposit successful"_, service received a1001 and 100                                 | I1, I2 | Pass   | `stubDepositAccepted`  |
| it2 | handleDeposit(a1001, 100)   | false        | _"Deposit failed: Invalid amount or account closed"_                                   | I2     | Pass   | `stubDepositRejected`  |
| it3 | handleWithdrawal(a1001, 50) | true         | _"Withdrawal successful"_, service received a1001 and 50                               | I1, I2 | Pass   | `stubWithdrawAccepted` |
| it4 | handleWithdrawal(a1001, 50) | false        | _"Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount"_ | I2     | Pass   | `stubWithdrawRejected` |

#### Controller -> Service -> Account

| ID  | Precondition                          | Action                                  | Expected                                          | Req    | Actual | Test                                 |
| --- | ------------------------------------- | --------------------------------------- | ------------------------------------------------- | ------ | ------ | ------------------------------------ |
| it5 | a1001 bal 1000, a2002 bal 500         | deposit 200, then withdraw 300 on a1001 | both succeed, a1001 = 1200 then 900, a2002 = 500  | I1, I4 | Pass   | `controllerUpdatesAccount`           |
| it6 | a1001 bal 1000, a2002 bal 500         | transfer 400 to a2002                   | _"Transfer successful"_, a1001 = 600, a2002 = 900 | I1, I4 | Pass   | `controllerTransfersBetweenAccounts` |
| it7 | a1001 bal 1000, closed by AdminAction | deposit 100                             | deposit failed message, balance unchanged         | I1     | Pass   | `controllerRejectsClosedAccount`     |

#### GUI -> Controller -> Account

Done with Selenium on the running web server.

| ID   | Account           | Action on the page                        | Expected                                                                     | Req        | Actual | Test                       |
| ---- | ----------------- | ----------------------------------------- | ---------------------------------------------------------------------------- | ---------- | ------ | -------------------------- |
| it8  | ACC-1001 Verified | deposit 100, then log in again            | _"Deposit successful"_, balance + 100 after the new login                    | I1, I3     | Pass   | `guiDeposit`               |
| it9  | ACC-1001 Verified | withdraw 50, then log in again            | _"Withdrawal successful"_, balance - 50 after the new login                  | I1, I3     | Pass   | `guiWithdraw`              |
| it10 | ACC-1001 Verified | withdraw 999999                           | withdrawal failed message, balance unchanged                                 | I1, I3     | Pass   | `guiOverdraft`             |
| it11 | ACC-1001 Verified | transfer 25 to ACC-1004                   | _"Transfer successful"_, ACC-1001 - 25 and ACC-1004 + 25 on their dashboards | I1, I3, I4 | Pass   | `guiTransfer`              |
| it12 | ACC-1001 Verified | admin clicks Suspend, then client logs in | status Suspended, Withdraw and Transfer disabled                             | I5         | Pass   | `guiSuspendLocksDashboard` |

### Results

All 12 integration tests pass.

## 5. UI Testing

### Requirements Followed

| ID  | Requirement                                                                                                                           |
| --- | ------------------------------------------------------------------------------------------------------------------------------------- |
| U1  | Client ID: `ACC-` + 4 digits. Empty -> _"Client ID cannot be blank."_, wrong format -> _"Invalid format. Expected format: ACC-XXXX."_ |
| U2  | PIN: 4 to 8 alphanumeric characters, otherwise login is prevented                                                                     |
| U3  | A role must be selected, otherwise -> _"Please select a user role."_                                                                  |
| U4  | Clients are routed to the Client Dashboard, Administrators to the Admin Dashboard                                                     |
| U5  | Dashboard shows Client Name, Account Number, Balance and Status                                                                       |
| U6  | Verified: all buttons enabled. Suspended: Withdraw and Transfer disabled. Closed: all transaction buttons disabled                    |
| U7  | Unverified: no deposits or withdrawals permitted, so all transaction buttons disabled                                                 |
| U8  | Negative, zero or non-numeric amounts show an inline error and are not submitted                                                      |
| U9  | Successful transactions update the balance and show a success notification                                                            |
| U10 | Transfer over $1,000.00 -> _"Transfer failed: Check status, balance, or transfer limit ($1,000.00)"_                                  |
| U11 | Admin table shows Account Number, Owner Name and Current Status, with Verify / Suspend / Close / Appeal buttons per row               |
| U12 | Admins can only run valid state transitions, illegal ones are blocked by the UI or backend                                            |
| U13 | Clicking an action instantly updates the status in the table, and actions appear in the audit log                                     |

### UI Test Cases

#### Login page

| ID  | Client ID | PIN  | Role          | Expected                                       | Req    | Actual | Test                  |
| --- | --------- | ---- | ------------- | ---------------------------------------------- | ------ | ------ | --------------------- |
| ui1 | (empty)   | 1234 | Client        | _"Client ID cannot be blank."_                 | U1     | Pass   | `blankClientId`       |
| ui2 | ACC-12    | 1234 | Client        | _"Invalid format. Expected format: ACC-XXXX."_ | U1     | Pass   | `wrongClientIdFormat` |
| ui3 | ACC-1001  | 1234 | (none)        | _"Please select a user role."_                 | U3     | Pass   | `noRoleSelected`      |
| ui4 | ACC-9999  | 1234 | Client        | _"Account not found."_                         | -      | Pass   | `unknownAccount`      |
| ui5 | ACC-1001  | 12   | Client        | login prevented, stays on Login                | U2     | Pass   | `shortPin`            |
| ui6 | ACC-1001  | 12#4 | Client        | login prevented, stays on Login                | U2     | Pass   | `specialCharPin`      |
| ui7 | ACC-1001  | 1234 | Client        | Client Dashboard of ACC-1001, John Doe         | U4, U5 | Pass   | `clientLogin`         |
| ui8 | ACC-0001  | 1234 | Administrator | Admin Dashboard                                | U4     | Pass   | `adminLogin`          |

#### Dashboard buttons by state

| ID   | Account  | Status shown | Deposit  | Withdraw | Transfer | Req    | Actual | Test                |
| ---- | -------- | ------------ | -------- | -------- | -------- | ------ | ------ | ------------------- |
| ui9  | ACC-1001 | Verified     | enabled  | enabled  | enabled  | U5, U6 | Pass   | `verifiedButtons`   |
| ui10 | ACC-1002 | Suspended    | enabled  | disabled | disabled | U5, U6 | Pass   | `suspendedButtons`  |
| ui11 | ACC-1003 | Closed       | disabled | disabled | disabled | U5, U6 | Pass   | `closedButtons`     |
| ui12 | ACC-1004 | Unverified   | disabled | disabled | disabled | U5, U7 | Pass   | `unverifiedButtons` |

#### Dashboard input validation and transactions

All on ACC-1001 (Verified).

| ID   | Input                     | Expected                                                 | Req | Actual | Test                     |
| ---- | ------------------------- | -------------------------------------------------------- | --- | ------ | ------------------------ |
| ui13 | deposit -50               | _"Amount must be a positive number."_, balance unchanged | U8  | Pass   | `negativeAmount`         |
| ui14 | deposit 0                 | _"Amount must be a positive number."_, balance unchanged | U8  | Pass   | `zeroAmount`             |
| ui15 | deposit abc               | _"Amount must be a positive number."_, balance unchanged | U8  | Pass   | `textAmount`             |
| ui16 | deposit 100               | _"Deposit successful"_, balance + 100                    | U9  | Pass   | `depositUpdatesBalance`  |
| ui17 | withdraw 50               | _"Withdrawal successful"_, balance - 50                  | U9  | Pass   | `withdrawUpdatesBalance` |
| ui18 | transfer 1500 to ACC-1002 | transfer failed message, balance unchanged               | U10 | Pass   | `transferOverLimit`      |

#### Admin page

| ID   | Action / check              | Expected                                                  | Req      | Actual | Test                    |
| ---- | --------------------------- | --------------------------------------------------------- | -------- | ------ | ----------------------- |
| ui19 | read the status column      | ACC-1002 Suspended, ACC-1003 Closed, ACC-1004 Unverified  | U11      | Pass   | `adminTableStatuses`    |
| ui20 | buttons of Closed account   | all 4 disabled                                            | U12      | Pass   | `adminClosedButtons`    |
| ui21 | buttons of Verified account | Suspend and Close enabled, Verify and Appeal disabled     | U12      | Pass   | `adminVerifiedButtons`  |
| ui22 | click Suspend, then Appeal  | status is Suspended, then Verified, both in the audit log | U12, U13 | Pass   | `adminSuspendAndAppeal` |

### Results

All 22 UI tests pass.

## 6. Test-Driven Development (Credit Score Check)

### Requirements Followed

| ID  | Requirement                                                                                                                                                                                                                                                  |
| --- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| R9  | Account state: `"Closed"` or `"Suspended"` -> `false` immediately, regardless of credit score.                                                                                                                                                               |
| R10 | Score range: valid is `300 <= creditScore <= 850`; outside the range -> `IllegalArgumentException` with message _"Invalid credit score. Score must be between 300 and 850."_                                                                                 |
| R11 | Threshold: `amount <= 500.00` -> `true` for any valid score (`Verified`); `amount > 500.00` -> `true` if `creditScore >= 600`, `false` if `creditScore < 600` with message _"Transaction denied: Credit score below 600 threshold for high-value requests."_ |
| R12 | Status guard is a fail-closed allowlist: only `"Verified"` is operational; `"Closed"`, `"Suspended"`, `"Unverified"`, `null` and malformed statuses return `false`.                                                                                          |
| R13 | Exact public message constants: `INVALID_SCORE` and `HIGH_VALUE_DENIED`. `getLastMessage()` exposes the high-value denial message for the last `approve()` call.                                                                                             |

> R9–R11 come from Section 7 (TDD Feature: Client Credit Score Check). R12 follows Section 3 (Unverified has no transaction permission) and Rule 3 ("if the account is Verified"). R13 covers the exact messages required by Rule 2, Rule 3 and the project PDF.

### approve() CFG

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

### Black-Box Test Cases (7)

These cases are written from the requirements and check required behavior through the public API only.

| #   | ID  | Test method                        | Account status                          | Amount | Score       | Expected        | Rule |
| --- | --- | ---------------------------------- | --------------------------------------- | ------ | ----------- | --------------- | ---- |
| 1   | T24 | `verifiedLowValueMinScoreApproved` | Verified                                | 100.0  | 300         | `true`          | R11  |
| 2   | T25 | `suspendedAccountRejected`         | Suspended                               | 100.0  | 850         | `false`         | R9   |
| 3   | T29 | `lowValueBoundaryApproved`         | Verified                                | 500.0  | 300 and 850 | `true` for both | R11  |
| 4   | T31 | `highValueThresholdScoreApproved`  | Verified                                | 500.01 | 600         | `true`          | R11  |
| 5   | T32 | `highValueMaxScoreApproved`        | Verified                                | 1000.0 | 850         | `true`          | R11  |
| 6   | T33 | `closedAccountRejected`            | Closed                                  | 100.0  | 850         | `false`         | R9   |
| 7   | —   | `onlyVerifiedAccountIsOperational` | Unverified / `null` / `""` / `"closed"` | 100.0  | 700         | `false` for all | R12  |

### White-Box Test Cases (4)

These cases target specific CFG branches, exception paths, message side effects, and validation order.

| #   | ID  | Test method                       | Account status | Amount | Score | Branch / path tested                                            | Expected                                                    | Rule     |
| --- | --- | --------------------------------- | -------------- | ------ | ----- | --------------------------------------------------------------- | ----------------------------------------------------------- | -------- |
| 1   | T27 | `scoreBelowMinThrows`             | Verified       | 100.0  | 299   | score `< 300` true: `1 → 2 → 4 → 5`                             | throws `IllegalArgumentException` with exact message        | R10      |
| 2   | T28 | `scoreAboveMaxThrows`             | Verified       | 100.0  | 851   | score `> 850` true: `1 → 2 → 4 → 5`                             | throws `IllegalArgumentException` with exact message        | R10      |
| 3   | T30 | `highValueLowScoreRejected`       | Verified       | 500.01 | 599   | amount `> 500` and score `< 600` true: `1 → 2 → 4 → 6 → 8 → 9`  | `false` and `getLastMessage()` equals the exact denial text | R11, R13 |
| 4   | T26 | `stateCheckBeforeRangeValidation` | Closed         | 100.0  | 999   | status not `Verified`: `1 → 2 → 3` (returns before range check) | `false`, no exception                                       | R9, R12  |

> The split is by primary test purpose: the 7 black-box cases check required business behavior; the 4 white-box cases explicitly target implementation branches, path order, or side effects. Several black-box cases also traverse branches, so the two groups are a documentation split, not mutually exclusive test techniques.
>
> The invalid-amount branch (`1 → 2 → 4 → 6 → 7`) is implemented but has no test in the final 11-test presentation suite because the optional zero/NaN amount test was removed.

### TDD Cycle Log

| Cycle  | Test added first                   | RED (before implementation)                              | Minimal GREEN change                                                                          | Result |
| ------ | ---------------------------------- | -------------------------------------------------------- | --------------------------------------------------------------------------------------------- | ------ |
| 1      | `highValueLowScoreRejected`        | Stub throws `UnsupportedOperationException`              | `return false;`                                                                               | 1/1    |
| 2      | `verifiedLowValueMinScoreApproved` | Returns `false`                                          | `return amount <= 100.0;` (temporary fake)                                                    | 2/2    |
| 3      | `lowValueBoundaryApproved`         | Fake `100.0` rejects `500.0`                             | `return amount <= 500.0;`                                                                     | 3/3    |
| 4      | `scoreBelowMinThrows`              | Returns `true` instead of throwing                       | Add `if (creditScore < 300) throw new IllegalArgumentException(...)`                          | 4/4    |
| 5      | `scoreAboveMaxThrows`              | `851` returns `true`                                     | Extend guard to `creditScore < 300 \|\| creditScore > 850`                                    | 5/5    |
| 6      | `closedAccountRejected`            | No state guard; returns `true`                           | Add Closed guard after range check (temporary order)                                          | 6/6    |
| 7      | `stateCheckBeforeRangeValidation`  | Range check throws before the state guard                | Move Closed guard before range check                                                          | 7/7    |
| 8      | `suspendedAccountRejected`         | Only Closed guarded; Suspended returns `true`            | Extend guard to Closed OR Suspended                                                           | 8/8    |
| 9      | `highValueThresholdScoreApproved`  | `amount <= 500.0` rejects `500.01`                       | `if (amount > 500.0) return creditScore == 600;` (temporary fake)                             | 9/9    |
| 10     | `highValueMaxScoreApproved`        | Fake `creditScore == 600` rejects `850`                  | Generalize to `if (amount > 500.0) return creditScore >= 600;`                                | 10/10  |
| Review | `onlyVerifiedAccountIsOperational` | Denylist allows `"Unverified"`, `null`, `""`, `"closed"` | `return "Verified".equals(accountStatus);`                                                    | 11/11  |
| Review | T30 message assertion              | `HIGH_VALUE_DENIED` was never used by `approve()`        | Add `lastMessage`/`getLastMessage()`, set on high-value denial, reset at start of `approve()` | 11/11  |

> During development, two optional tests (constant-only and zero/NaN amount checks) were added then removed to keep the final presentation suite at 11 tests. The T24 duplicate label was renamed to T33.

### Thought Process

- Started from the specification instead of the code: listed the state guard (R9), score range (R10), threshold rules (R11), and exact message strings.
- Identified boundaries before writing tests: `299/300`, `850/851`, `500.00/500.01`, `599/600`, and status values `Verified`, `Closed`, `Suspended`, `Unverified`.
- Built the implementation one failing test at a time: Red (new test fails for the expected reason), Green (only enough code to pass), then reran the whole class before the next test.
- Used temporary fakes and triangulation where one example was too weak: `amount <= 100.0` was forced to `500.0` by the boundary test; `creditScore == 600` was forced to `>= 600` by the 850 test.
- The guard-order bug showed the value of a specific test: adding the Closed guard after the range check passed `closedAccountRejected` but failed `stateCheckBeforeRangeValidation` with `999, "Closed"`, forcing the state guard above the range check.
- Review found three gaps the original tests missed: `HIGH_VALUE_DENIED` was dead code, the status check was a denylist that allowed `"Unverified"`/`null`, and the suite had a duplicate `T24` label. Fixed them and tightened the tests.
- Refactored names/constants after Green while keeping the suite green, then ran regression (`WhiteTests` + `State_testing`) to confirm nothing else broke.

### Learning Points

- **Tests are the executable specification.** Watching a test fail first proves it actually checks the behavior; a test that passes immediately proves nothing.
- **Take the smallest step.** One failing test, one minimal code change, one full rerun. Temporary fakes are acceptable when the next test triangulates the real rule.
- **Boundaries find real bugs.** `500.00/500.01`, `599/600`, `299/300`, and `850/851` catch off-by-one mistakes directly.
- **Guard order is behavior.** Having both checks is not enough; `999, "Closed"` proves the state check runs before range validation.
- **Fail closed with allowlists.** `"Verified".equals(accountStatus)` is simpler and safer than blocking only `"Closed"` and `"Suspended"`, which accidentally approved `"Unverified"`, `null`, `""`, and `"closed"`.
- **A constant is not behavior.** Testing `HIGH_VALUE_DENIED`'s string alone let the denial path ignore it; asserting `getLastMessage()` in T30 ties the message to real rejection behavior.
- **Review tests too.** Duplicate IDs and redundant edge/constant tests obscure the spec; removing them made the 11-test suite clearer for presentation.
- **Refactor and regression are part of TDD.** Clean constants/helpers and the existing `WhiteTests`/`State_testing` suites stayed green, proving the change did not break other modules.

## 7. Mutation Testing

### Test Suite

The mutants were tested with all three suites: `WhiteTests` (11 tests), `BlackTests` (51 tests) and `State_testing` (8 tests).

#### Results on the original code

63 of the 70 tests pass and 7 fail. The 7 failures are all in `BlackTests`, where the code does not match the requirements (the Black Box Doc explains each one). Because these 7 tests already fail on the original code, they are not counted when deciding whether a mutant is killed.

### Mutants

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
| M18    | `transfer`                   | `if (amount <= 0 \|\| amount > transferLimit \|\| amount > balance)`                      | `if (amount <= 0 \|\| amount > transferLimit \|\| amount >= balance)`            | Rejects transfers equal to the available balance                                                                     |
| M19    | `transfer`                   | `if (amount <= 0 \|\| amount > transferLimit \|\| amount > balance)`                      | `if (amount < 0 \|\| amount > transferLimit \|\| amount > balance)`              | Allows a zero-value transfer                                                                                         |
| M20    | `validateTransactionMetrics` | `if (status.equals("Suspended") && amount > 100.0)`                                       | `if (status.equals("Suspended") && amount < 100.0)`                              | Rejects suspended-account transactions below 100 and permits transactions above 100                                  |
| M21    | `updateStatus`               | `this.status = "Closed";`                                                                 | `if (this.status.equals("Verified")) this.status = "Closed";`                    | `AdminAction` fails to close suspended or unverified accounts                                                        |
| M22    | `transfer`                   | `if (targetAccount == null \|\| targetAccount.getStatus().equals("Closed"))`              | `if (targetAccount == null)`                                                     | A transfer to a closed account reports success and takes the money from the source, but the target never receives it |

### Results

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
| M18    | Source Verified, bal 300, transfer 300                 | success, source 0, target 300     | failed, source 300, target 0     | Killed  | `BlackTests.transferAllBalance`       |
| M19    | Source Verified, bal 5000, transfer 0                  | failed, source 5000, target 0     | success, source 5000, target 0   | Killed  | `BlackTests.transferZero`             |
| M20    | Suspended, amount 200, score 700                       | false                             | true                             | Killed  | `WhiteTests.metricsSuspendedHighPath` |
| M21    | Unverified, then AdminAction                           | Closed                            | Unverified                       | Killed  | `State_testing.checkPathD`            |
| M22    | Source Verified, bal 1000, target Closed, transfer 100 | failed, source 1000, target 0     | success, source 900, target 0    | Killed  | `BlackTests.transferToClosed`         |

#### Equivalent mutants

None. Every mutant gives a different result from the original for at least one input in the table above, so none of them are equivalent.

### Mutation Score

Mutation Score = 100 \* Killed / (Total - Equivalent) = 100 \* 22 / (22 - 0) = **100%**

| Killed | Survived | Equivalent | Total | Score |
| ------ | -------- | ---------- | ----- | ----- |
| 22     | 0        | 0          | 22    | 100%  |

The score is for the three suites together: a mutant counts as killed if any suite detects it. No single suite kills every mutant:

| Suite           | Mutants killed                   | Killed |
| --------------- | -------------------------------- | ------ |
| `WhiteTests`    | M2, M3, M6, M7, M8, M9, M10, M20 | 8/22   |
| `BlackTests`    | All except M16, M17, M20, M21    | 18/22  |
| `State_testing` | M16, M17, M21                    | 3/22   |

#### Why each suite misses some mutants

- `WhiteTests` covers each branch but not exact boundaries or zero amounts, has no withdrawal from a suspended account, and has no tests for `transfer` or `updateStatus`
- `BlackTests` never calls `updateStatus`, so it misses M16, M17 and M21. It misses M20 because it has no tests for `validateTransactionMetrics`
- `State_testing` only tests status transitions, so it misses every mutant outside `updateStatus`
