# Transaction Types

Currently, transaction types are intentionally kept simple and categorized into three primary types: **Normal Transfer**, **Asset Expense Transfer**, and **FX Transfer**. Each type represents a distinct financial operation with its own underlying processing logic, accounting implications, and transaction workflow.

Rather than introducing a large number of transaction types to represent every possible financial scenario, the system maintains a relatively small set of fundamental transaction categories. This approach allows transaction processing to remain flexible while accommodating different financial operations through their respective execution logic and transaction structures.

In addition, each transaction type is responsible for defining the accounting direction in which the transaction is interpreted and processed. This includes determining how debit and credit entries are treated according to the underlying financial operation. For instance, an **Asset Expense Transfer** may require the system to interpret a debit direction as a credit direction, depending on the accounting treatment associated with the operation. This directional behavior is handled according to the selected transaction type rather than being universally applied across all transaction categories.

The currently supported transaction types are described below:

- **Normal Transfer** - Represents a standard fund transfer between accounts, where the transaction does not require foreign exchange conversion or specialized asset expense handling. Its accounting directions follow the standard transfer rules.
- **Asset Expense Transfer** - Represents a financial operation involving asset related expenses, where the transaction requires specialized handling of the associated accounts and accounting entries. Its accounting directions may be interpreted differently from those of a normal transfer, including the reversal of debit and credit directions where applicable.
- **FX Transfer** - Represents a foreign exchange transaction involving the conversion or transfer of funds across different currencies, requiring the appropriate exchange rates and currency specific accounting treatment.

Simply as:

<img src="../../draws/img/transaction/transactiontype1.jpg" width="1100">

These categories provide the foundation for the transaction processing engine's financial operations. As the system evolves, additional transaction types may be introduced when new financial operations require distinct processing behavior.

---

> **[To Table of Contents](../../README.md)**