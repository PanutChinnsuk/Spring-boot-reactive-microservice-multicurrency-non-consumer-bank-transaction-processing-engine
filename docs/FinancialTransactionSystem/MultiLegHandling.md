# Multi-Leg Transactions

A multi-leg transaction represents a financial operation composed of multiple interconnected financial movements, where each leg contributes to the overall transaction.
Unlike a conventional transfer, which typically involves a single source account and a single destination account, a multi-leg transaction allows multiple accounts, currencies, and financial movements to participate within a single transaction.
Each leg represents an individual financial movement and is processed according to its designated transaction type, accounting direction, currency, amount, and associated financial accounts.

The transaction as a whole is treated as a single business operation, even though its underlying financial movements may involve multiple accounts and currencies.
Multi-leg transactions are particularly useful for representing complex financial operations, including multi-party transfers, multi-currency settlements, foreign exchange conversions, chained currency conversions, and transactions involving multiple collection or settlement accounts.

The primary objective is to represent complex financial operations through a structured and auditable transaction model while preserving the integrity of the underlying ledger.

---

## Transaction Structure

A multi-leg transaction consists of a parent transaction and multiple individual financial legs.

### Transaction

The transaction represents the overall business operation that groups all associated financial legs together.
It establishes the context in which the financial movements are executed, validated, and recorded.
All legs belonging to the same transaction collectively represent the financial outcome of the operation.

### Transaction Leg

A transaction leg represents an individual financial movement within the parent transaction.
Each leg defines its own financial instructions, which may include:

- Source account
- Destination account
- Policies that define the processing behavior of an individual leg and may influence other related legs
- Points to determine which related data to use, or instructions on how the system should process it
- Transaction amount
- Accounting direction
- Applied exchange rates and records
- Associated ledger entries
- The parent transaction
- Individual financial legs
- Participating accounts
- Currency denominations
- Debit and credit directions
- Relationships between the legs
- Foreign exchange conversion paths, when applicable

The relationship between individual legs is determined by the transaction's underlying business logic rather than by the number of legs alone.

The following diagrams illustrate one possible execution approach for the given transaction scenario. However, the same financial operation can be executed through multiple alternative multi-leg transaction structures, depending on requirements, and processing instructions.

For example:

- <span style="color: #D3D3D3;">Grey Line</span> represents the direction of fund movement.
- <span style="color: #FFFFFF;">White Line</span> represents the instructions applied to each leg.
- <span style="color: #00FF00;">Green Line</span> represents the outcome of the applied instructions.


In the following cases, clearing accounts can be used to temporarily hold funds or act as a correction. However, for straightforward flows, the transactions below will use clearing accounts as a balancing counterpart to record the amount transferred from debit to credit. <br>

From [Current Transfer Features](../../docs/CurrentImplementation/CurrentTransferFeatures.md) (Case 3) <br>

<img src="../../draws/img/transfercase/XtoBAtoC.jpg" width="770">

Can be executed as:

<img src="../../draws/img/transaction/MultiLegExample1.jpg" width="1100">

From the leg's perspective:

<img src="../../draws/img/transaction/MultiLegExample1_1.jpg" width="1100">

---

In this case, the transaction introduces a new type of account into the flow: the Collector. Its purpose is to collect the Base Foreign amount in the bank's base currency. The Collector can also be denominated in the same currency as the Base Foreign used to transfer funds to another foreign account.
(Base Foreign represents the foreign account currency used to transfer funds to another foreign account. For example, in a CAD to THB transfer, CAD is the Base Foreign of this leg.)

From [Current Transfer Features](../../docs/CurrentImplementation/CurrentTransferFeatures.md) (Case 19) <br>

<img src="../../draws/img/transfercase/FxToFxMultileg3.jpg" width="770">

Can be executed as:

<img src="../../draws/img/transaction/MultiLegExample2.jpg" width="1100">

From the leg's perspective:

<img src="../../draws/img/transaction/MultiLegExample2_1.jpg" width="1100">

---

> **[To Table of Contents](../../README.md)**

