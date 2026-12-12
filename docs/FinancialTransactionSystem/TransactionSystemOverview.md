# Financial Transaction System

The Ledger System organizes financial transaction records through a hierarchical structure consisting of a Main Transaction and its associated transaction lines. Each line maintains Transfer Data and Ledger Data, representing the operational and accounting aspects of a financial movement, respectively.

---

### Transfer Data

- Defines the movement of funds between accounts, such as transaction amount, source and destination accounts, and directions.

### Ledger Data

- Represents the accounting classification associated with the financial movement, such as ASSET, LIABILITY, EXPENSE, REVENUE, and EQUITY. <br>

This separation enables the banking engine to represent financial movements independently from their accounting classifications while maintaining a structured relationship between transaction records and their corresponding ledger data.

Simply as:  

<img src="../../draws/img/ledger/LedgerDefault.jpg" width="1100">

---

#### However, a transaction may contain additional information depending on the scenario. For example:

- A transaction with multiple lines, foreign accounts, and base accounts will provide additional information about its destinations and FX rate records.

<img src="../../draws/img/ledger/LedgerMany.jpg" width="1100">

---

- A transaction originating from an account that needs to pay off its overdraft, which is recorded in the Account Service, will attach information about the overdraft records associated with the transaction.

<img src="../../draws/img/ledger/OverdraftLedger.jpg" width="1100">

---

- If a transaction is simple enough, e.g., a single FX rate or direction is used for the entire operation, or the transaction is marked as a reversal, the relevant information will be attached directly to the transaction's profile for easier tracking.

<img src="../../draws/img/ledger/LedgerEasy.jpg" width="1100">


---

> **[To Table of Contents](../../README.md)**