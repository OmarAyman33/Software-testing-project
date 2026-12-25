# State tests

These are the minimum test cases to pass by every state

![[Pasted image 20261212161531.png]]

This one does that

# Event tests
| Event                                                       | Transition(s)                                                                                             | Guard                                                                                                                                                            |
| ----------------------------------------------------------- | --------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Register                                                    | T1: Init → Unverified                                                                                     | Valid onboarding data                                                                                                                                            |
| AdminAction{<br>AdminVerify,<br>AdminReject,<br>AdminClose} | T2: Unverified → Verified<br>T3: Unverified → Closed<br>T5: Verified → Closed  <br>T7: Suspended → Closed | T2: KYC documents verified by admin<br>T3:Documents invalid or timeout<br>T5: client request or compliance closure  <br>T7: unresolved violation / permanent ban |
| Violation                                                   | T4: Verified → Suspended                                                                                  | Suspicious activity / fraud detected                                                                                                                             |
| Appeal                                                      | T6: Suspended → Verified                                                                                  | Client submits appeal and fee paid                                                                                                                               |
| AdminVerify                                                 | Unverified → Verified                                                                                     | KYC documents verified                                                                                                                                           |


![[Pasted image 20261225175129.png]]


Since AdminVerify , AdminReject , AdminClose dont exist in the code and are summed up into AdminAction so i will treat the three of them as 1 singular event and thus this satisfies full event coverage.
# Transition coverage
| Event       | From → To             | Guard (from your table)                  |
| ----------- | --------------------- | ---------------------------------------- |
| Register    | Init → Unverified     | Valid onboarding data                    |
| AdminVerify | Unverified → Verified | KYC documents verified                   |
| AdminReject | Unverified → Closed   | Documents invalid **or** timeout         |
| Violation   | Verified → Suspended  | Suspicious activity / fraud              |
| AdminClose  | Verified → Closed     | Client request **or** compliance closure |
| Appeal      | Suspended → Verified  | Appeal submitted **and** fee paid        |
| AdminClose  | Suspended → Closed    | Unresolved violation / permanent ban     |

![[Pasted image 20261212170106.png]]


This covers every possible transition as seen in the project description.