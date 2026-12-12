### deposit() CFG

```mermaid
flowchart TD
    N1([1 start]) --> N2{"2 d1: status Closed OR amount ≤ 0"}
    N2 -- true --> N3[3 return false]
    N2 -- false --> N4[4 balance += amount]
    N4 --> N5[5 return true]
    N3 --> E([end])
    N5 --> E
```

### withdraw() CFG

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

### validateTransactionMetrics() CFG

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

## White-Box Test Cases

### deposit()

| ID   | Account            | Amount | Branch tested     | Expected       |
| ---- | ------------------ | ------ | ----------------- | -------------- |
| wbD1 | Closed, bal 1000   | 100    | closed check true | false          |
| wbD3 | Verified, bal 1000 | 100    | all checks false  | true, bal 1100 |

1 → 2 → 3
1 → 2 → 4 → 5

### withdraw()

| ID   | Account           | Amount | Branch tested        | Expected      |
| ---- | ----------------- | ------ | -------------------- | ------------- |
| wbW1 | Closed, bal 500   | 100    | closed check true    | false         |
| wbW3 | Verified, bal 500 | -50    | amount <= 0 true     | false         |
| wbW4 | Verified, bal 500 | 600    | overdraft check true | false         |
| wbW5 | Verified, bal 500 | 200    | all checks false     | true, bal 300 |

1 → 2 → 3
1 → 2 → 4 → 5
1 → 2 → 4 → 6 → 7

### validateTransactionMetrics()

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
