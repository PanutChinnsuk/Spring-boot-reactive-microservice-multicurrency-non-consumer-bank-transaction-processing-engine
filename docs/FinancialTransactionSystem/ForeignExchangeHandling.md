# Foreign Exchange Operations

Foreign Exchange operations represent financial transactions involving the conversion of funds between different currencies. Each FX related transaction line may specify a rate type to determine how its exchange rate is interpreted and applied.

The primarily used types: **BID**, **ASK**, **MID**, **TREASURY**, and **NONE**. Each type serves a distinct purpose in currency conversion and transaction representation.

## FX Rate Types

| Rate Type | Description                                                                                                                                                         |
|---|---------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **BID** | Represents the bid exchange rate, used when the institution buys the base currency from the counterparty.                                                           |
| **ASK** | Represents the ask exchange rate, used when the institution sells the base currency to the counterparty.                                                            |
| **MID** | Represents the midpoint between the bid and ask rates. It is supported for potential future use cases.                                                              |
| **TREASURY** | Used when a transaction cannot explicitly identify its FX direction, or when treasury based rate handling is required for future use cases.                         |
| **NONE** | Indicates that no FX rate is applied. It is used for non FX transaction lines, as well as base currency account lines that do not participate in the FX conversion. |

## Currency Conversion

For example, a conversion from CAD to THB using an assumed exchange rate. Simply as:

<img src="../../draws/img/transaction/FxTransfer.jpg" width="1100">

And implementations can easily include:

<img src="../../draws/img/transaction/FxTransfer2.jpg" width="1100">

The converted amount is determined by the applicable exchange rate:

**Converted Amount = Source Amount (Multiply or Divide) Applied Exchange Rate**

The selected rate type determines which rate is applied during the conversion. The rate selection depends on the transaction's FX direction and the role of the associated transaction line.

## Currency Handling

Foreign exchange transfers involve the conversion and collection of funds across different currencies:

- The source and destination accounts may use different currencies.
- The transfer amount is expressed in the source account's currency.
- An applicable FX exchange rate is used to determine the converted amount.
- The original source amount is collected through the institution's clearing or collecting accounts.
- The destination receives the converted amount in its respective currency.

---

> **[To Table of Contents](../../README.md)**

