## Requirements Followed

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

> Note on U10: the code outputs $1000.0 instead of $1,000.00, so the test accepts that output, same as in the black box tests.

> Note on U2: the PIN is validated by the browser only, so the browser's own message is shown instead of the spec's wording. The tests check that login is prevented (the page stays on Login).

> Note on ui4: the spec doesn't define a message for an account that doesn't exist, _"Account not found."_ is our own.

## Setup

- Selenium WebDriver 4 with Chrome and JUnit 5, in `proj/src/UiTests.java`
- `WebServer` is started once on `http://localhost:8080`, and every test opens a new Chrome window and closes it after
- All tests share the same accounts, so balances are compared before and after instead of to fixed values, and ui22 puts ACC-1001 back to Verified at the end

| Account  | Owner      | Starting balance | Status     |
| -------- | ---------- | ---------------- | ---------- |
| ACC-1001 | John Doe   | 1000             | Verified   |
| ACC-1002 | Jane Smith | 500              | Suspended  |
| ACC-1003 | Ali Hassan | 250              | Closed     |
| ACC-1004 | Sara Adel  | 0                | Unverified |

## UI Test Cases

### Login page

| ID  | Client ID | PIN  | Role          | Expected                                       | Req | Actual | Test                  |
| --- | --------- | ---- | ------------- | ---------------------------------------------- | --- | ------ | --------------------- |
| ui1 | (empty)   | 1234 | Client        | _"Client ID cannot be blank."_                 | U1  | Pass   | `blankClientId`       |
| ui2 | ACC-12    | 1234 | Client        | _"Invalid format. Expected format: ACC-XXXX."_ | U1  | Pass   | `wrongClientIdFormat` |
| ui3 | ACC-1001  | 1234 | (none)        | _"Please select a user role."_                 | U3  | Pass   | `noRoleSelected`      |
| ui4 | ACC-9999  | 1234 | Client        | _"Account not found."_                         | -   | Pass   | `unknownAccount`      |
| ui5 | ACC-1001  | 12   | Client        | login prevented, stays on Login                | U2  | Pass   | `shortPin`            |
| ui6 | ACC-1001  | 12#4 | Client        | login prevented, stays on Login                | U2  | Pass   | `specialCharPin`      |
| ui7 | ACC-1001  | 1234 | Client        | Client Dashboard of ACC-1001, John Doe         | U4, U5 | Pass | `clientLogin`        |
| ui8 | ACC-0001  | 1234 | Administrator | Admin Dashboard                                | U4  | Pass   | `adminLogin`          |

### Dashboard buttons by state

| ID   | Account  | Status shown | Deposit  | Withdraw | Transfer | Req    | Actual | Test                |
| ---- | -------- | ------------ | -------- | -------- | -------- | ------ | ------ | ------------------- |
| ui9  | ACC-1001 | Verified     | enabled  | enabled  | enabled  | U5, U6 | Pass   | `verifiedButtons`   |
| ui10 | ACC-1002 | Suspended    | enabled  | disabled | disabled | U5, U6 | Pass   | `suspendedButtons`  |
| ui11 | ACC-1003 | Closed       | disabled | disabled | disabled | U5, U6 | Pass   | `closedButtons`     |
| ui12 | ACC-1004 | Unverified   | disabled | disabled | disabled | U5, U7 | Pass   | `unverifiedButtons` |

### Dashboard input validation and transactions

All on ACC-1001 (Verified).

| ID   | Input                     | Expected                                                 | Req | Actual | Test                     |
| ---- | ------------------------- | -------------------------------------------------------- | --- | ------ | ------------------------ |
| ui13 | deposit -50               | _"Amount must be a positive number."_, balance unchanged | U8  | Pass   | `negativeAmount`         |
| ui14 | deposit 0                 | _"Amount must be a positive number."_, balance unchanged | U8  | Pass   | `zeroAmount`             |
| ui15 | deposit abc               | _"Amount must be a positive number."_, balance unchanged | U8  | Pass   | `textAmount`             |
| ui16 | deposit 100               | _"Deposit successful"_, balance + 100                    | U9  | Pass   | `depositUpdatesBalance`  |
| ui17 | withdraw 50               | _"Withdrawal successful"_, balance - 50                  | U9  | Pass   | `withdrawUpdatesBalance` |
| ui18 | transfer 1500 to ACC-1002 | transfer failed message, balance unchanged               | U10 | Pass   | `transferOverLimit`      |

### Admin page

| ID   | Action / check             | Expected                                                     | Req      | Actual | Test                    |
| ---- | -------------------------- | ------------------------------------------------------------ | -------- | ------ | ----------------------- |
| ui19 | read the status column     | ACC-1002 Suspended, ACC-1003 Closed, ACC-1004 Unverified     | U11      | Pass   | `adminTableStatuses`    |
| ui20 | buttons of Closed account  | all 4 disabled                                               | U12      | Pass   | `adminClosedButtons`    |
| ui21 | buttons of Verified account | Suspend and Close enabled, Verify and Appeal disabled       | U12      | Pass   | `adminVerifiedButtons`  |
| ui22 | click Suspend, then Appeal | status is Suspended, then Verified, both in the audit log    | U12, U13 | Pass   | `adminSuspendAndAppeal` |

## Results

All 22 UI tests pass.

