## Requirements Followed

| ID  | Requirement                                                                                                    |
| --- | -------------------------------------------------------------------------------------------------------------- |
| I1  | Deposit clicked -> controller -> `Account.deposit()`, same flow for withdraw and transfer                      |
| I2  | The controller works separately from the real service (service is stubbed)                                      |
| I3  | The response message is shown on the GUI (e.g. _"Deposit successful"_)                                         |
| I4  | A transaction changes the balance of the right account(s) only                                                 |
| I5  | Suspending an account from the admin page locks Withdraw and Transfer on that client's dashboard               |

## Integration Strategy

We used **sandwich integration**, with `ClientController` as the middle layer.

| Layer  | Unit                                                   | Job                                                   |
| ------ | ------------------------------------------------------ | ----------------------------------------------------- |
| Top    | `WebServer` + HTML pages (and `LoginController`)       | takes the clicks and shows the result                 |
| Middle | `ClientController`                                     | passes the request down, turns the result into a message |
| Bottom | `AccountService`                                       | finds the account                                     |
| Bottom | `Account`                                              | holds the balance and status, applies the rules       |

| Step | Tests    | Real units                     | Replaced units                                        | Direction                                  |
| ---- | -------- | ------------------------------ | ----------------------------------------------------- | ------------------------------------------ |
| 1    | it1-it4  | Controller                     | service by a stub (`AccountStub`), GUI by a driver (JUnit) | starts in the middle                  |
| 2    | it5-it7  | Controller, Service, Account   | GUI by a driver (JUnit)                               | down: the stub is replaced by the real units |
| 3    | it8-it12 | GUI, Controller, Service, Account | none                                               | up: the driver is replaced by the real GUI |

`AccountService` and `Account` are added in one step because the service is very thin and `Account` is already unit tested in the black box and white box tests.
`TransactionProcessor` and `CreditScoreService` are not integrated because nothing in the system calls them, they only have unit tests.

## Integration Flow

### Deposit / Withdraw

```mermaid
flowchart LR
    A["dashboard.html<br>button clicked"] --> B["WebServer<br>checks amount > 0"]
    B --> C["ClientController<br>handleDeposit / handleWithdrawal"]
    C --> D["AccountService<br>processDeposit / processWithdrawal"]
    D --> E["Account<br>deposit / withdraw"]
    E -- true / false --> C
    C -- message --> A
```

### Transfer

```mermaid
flowchart LR
    A["dashboard.html<br>button clicked"] --> B["WebServer<br>checks amount > 0"]
    B --> C["ClientController<br>handleTransfer"]
    C --> D["AccountService<br>findAccount (source and target)"]
    C --> E["Account<br>transfer"]
    E -- true / false --> C
    C -- message --> A
```

## Integration Test Cases

### Controller with a stubbed service

`AccountStub` replaces `AccountService`. It returns a fixed result and saves what the controller sent to it.

| ID  | Call                        | Stub returns | Expected                                                                                              | Req    | Actual | Test                   |
| --- | --------------------------- | ------------ | ----------------------------------------------------------------------------------------------------- | ------ | ------ | ---------------------- |
| it1 | handleDeposit(a1001, 100)   | true         | _"Deposit successful"_, service received a1001 and 100                                                | I1, I2 | Pass   | `stubDepositAccepted`  |
| it2 | handleDeposit(a1001, 100)   | false        | _"Deposit failed: Invalid amount or account closed"_                                                  | I2     | Pass   | `stubDepositRejected`  |
| it3 | handleWithdrawal(a1001, 50) | true         | _"Withdrawal successful"_, service received a1001 and 50                                              | I1, I2 | Pass   | `stubWithdrawAccepted` |
| it4 | handleWithdrawal(a1001, 50) | false        | _"Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount"_                | I2     | Pass   | `stubWithdrawRejected` |

### Controller -> Service -> Account

| ID  | Precondition                       | Action                        | Expected                                             | Req    | Actual | Test                                 |
| --- | ---------------------------------- | ----------------------------- | ---------------------------------------------------- | ------ | ------ | ------------------------------------ |
| it5 | a1001 bal 1000, a2002 bal 500      | deposit 200, then withdraw 300 on a1001 | both succeed, a1001 = 1200 then 900, a2002 = 500 | I1, I4 | Pass | `controllerUpdatesAccount`         |
| it6 | a1001 bal 1000, a2002 bal 500      | transfer 400 to a2002         | _"Transfer successful"_, a1001 = 600, a2002 = 900    | I1, I4 | Pass   | `controllerTransfersBetweenAccounts` |
| it7 | a1001 bal 1000, closed by AdminAction | deposit 100                | deposit failed message, balance unchanged            | I1     | Pass   | `controllerRejectsClosedAccount`     |

### GUI -> Controller -> Account

Done with Selenium on the running web server.

| ID   | Account             | Action on the page                       | Expected                                                                     | Req        | Actual | Test                       |
| ---- | ------------------- | ---------------------------------------- | ---------------------------------------------------------------------------- | ---------- | ------ | -------------------------- |
| it8  | ACC-1001 Verified   | deposit 100, then log in again           | _"Deposit successful"_, balance + 100 after the new login                    | I1, I3     | Pass   | `guiDeposit`               |
| it9  | ACC-1001 Verified   | withdraw 50, then log in again           | _"Withdrawal successful"_, balance - 50 after the new login                  | I1, I3     | Pass   | `guiWithdraw`              |
| it10 | ACC-1001 Verified   | withdraw 999999                          | withdrawal failed message, balance unchanged                                 | I1, I3     | Pass   | `guiOverdraft`             |
| it11 | ACC-1001 Verified   | transfer 25 to ACC-1004                  | _"Transfer successful"_, ACC-1001 - 25 and ACC-1004 + 25 on their dashboards | I1, I3, I4 | Pass   | `guiTransfer`              |
| it12 | ACC-1001 Verified   | admin clicks Suspend, then client logs in | status Suspended, Withdraw and Transfer disabled                            | I5         | Pass   | `guiSuspendLocksDashboard` |

## Results

All 12 integration tests pass.
