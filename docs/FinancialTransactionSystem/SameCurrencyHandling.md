# Same Currency Transfers

A same-currency transfer represents a financial operation in which funds are transferred between accounts denominated in the same currency. Unlike foreign exchange operations, the transfer does not require currency conversion, and the transferred amount remains unchanged between the source and destination accounts.

The system identifies the currency shared by both accounts and processes the transfer using the original transaction amount.

## Transfer Representation

For example, a transfer of 100 USD from Account A to Account B. Simply as:

<img src="../../draws/img/transaction/samecurrencytransfer.jpg" width="1100">

Since both accounts are denominated in USD, the transfer preserves the original currency and amount.

| Source Account | Destination Account | Transfer Amount |
|---|---|---:|
| USD | USD | 100 USD |

No exchange rate is required for this operation.

## Currency Handling

Same currency transfers follow a straightforward currency handling process:

- The source and destination accounts share the same currency.
- The transfer amount is expressed in that shared currency.
- No foreign exchange rate is applied.
- The destination receives the transferred amount in the same currency.

---

> **[To Table of Contents](../../README.md)**
