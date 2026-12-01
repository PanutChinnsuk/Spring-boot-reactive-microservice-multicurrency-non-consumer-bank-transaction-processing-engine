> **DISCLAIMER:** This project was developed after [Monolith Multicurrency Consumer Bank Transaction Processing Engine](https://github.com/PanutChinnsuk/Spring-boot-monolith-multicurrency-consumer-bank-transaction-processing-engine). It builds upon the knowledge and engineering experience gained from the earlier project while taking on the challenge of designing and implementing a substantially different system from the ground up. The newer project adopts a completely new approach to system design, architecture, and implementation, focusing on reactive programming, microservice architecture, non-consumer banking transaction processing, handling larger transaction workloads, and exploring greater scalability through distributed services. Both projects build upon the engineering experience gained from one another while maintaining independently designed and implemented architectures.


# Reactive Microservice Multicurrency Non-Consumer Bank Transaction Processing Engine

> **Note:** This project is under active development, and its documentation is being progressively written.
---

## Table of Contents

1. [Overview](#1-overview)
2. [System Architecture](docs/Architecture/SystemArchitecture.md)
3. [Current Implemented Features](docs/CurrentImplementation/CurrentFeatures.md)
4. [Customer & Account Registration Workflows](docs/CustomerCases/CustomerCaseOverview.md)
   - [4.1 B2B Customer Onboarding](docs/CustomerCases/B2BCustomerOnboarding.md)
   - [4.2 User Registration & Authorization](docs/CustomerCases/UserRegistrationAuthorization.md)
   - [4.3 Account Provisioning](docs/CustomerCases/AccountProvisioning.md)
5. [Financial Transaction System](docs/FinancialTransactionSystem/TransactionSystemOverview.md)
   - [5.1 Transaction Types](docs/FinancialTransactionSystem/TransactionTypes.md)
   - [5.2 Same-Currency Transfers](docs/FinancialTransactionSystem/SameCurrencyHandling.md)
   - [5.3 Foreign Exchange Operations](docs/FinancialTransactionSystem/ForeignExchangeHandling.md)
   - [5.4 Multi-Leg Transaction Processing](docs/FinancialTransactionSystem/MultiLegHandling.md)
   - [5.5 Transaction Approval & Execution](docs/FinancialTransactionSystem/ApprovalAndExecution.md)
6. [Transaction Processing Pipelines](docs/TransactionProcessingPipelines/PIpelinesOverview.md)
   - [6.1 Registration Pipeline](docs/TransactionProcessingPipelines/RegistrationPipeline.md)
   - [6.2 Validation Pipeline](docs/TransactionProcessingPipelines/ValidationPipeline.md)
   - [6.3 Transaction Creation Pipeline](docs/TransactionProcessingPipelines/TransactionCreationPipeline.md)
   - [6.4 Execution & Ledger Posting Pipeline](docs/TransactionProcessingPipelines/ExecutionLedgerPostingPipeline.md)
   - [6.5 Concurrency Control & Worker Coordination](docs/TransactionProcessingPipelines/ConcurrencyAndWorkers.md)
7. [Financial Ledger & Accounting](docs/FinancialLedgerAccounting/FinancialOverview.md)
   - [7.1 Double-Entry Bookkeeping](docs/FinancialLedgerAccounting/EntryBookkeepingHandling.md)
   - [7.2 Immutable Ledger Entries](docs/FinancialLedgerAccounting/LedgerEntries.md)
   - [7.3 Accounting Invariants & Ledger Balancing](docs/FinancialLedgerAccounting/InvariantAndBalancingHandling.md)
8. [Transaction Lifecycle Management](docs/TransactionLifecycleManagement/LifecycleOverview.md)
   - [8.1 Transaction State Management](docs/TransactionLifecycleManagement/TransactionStateHandling.md)
   - [8.2 Cancellation & Reversal Operations](docs/TransactionLifecycleManagement/ReversalCancellationHandling.md)
   - [8.3 Refund Processing](docs/TransactionLifecycleManagement/RefundHandling.md)
   - [8.4 Overdraft & Balance Shortfall Management](docs/TransactionLifecycleManagement/OverdraftHandling.md)
9. [Cross-Service Communication & Authorization](docs/CrossServiceCommunicationAuthorization/CrossServiceOverview.md)
   - [9.1 Service Identity Management](docs/CrossServiceCommunicationAuthorization/ServiceIndentityHandling.md)
   - [9.2 JWT-Based Service Authorization](docs/CrossServiceCommunicationAuthorization/JWTUsageImplementation.md)
   - [9.3 Controller-Level Access Enforcement](docs/CrossServiceCommunicationAuthorization/ControllerLevelAccessHandling.md)
10. [Data Handling & Database Optimization](docs/DataHandlingDatabaseOptimization/DataHandlingOverview.md)
    - [10.1 Database Design](docs/DataHandlingDatabaseOptimization/DatabaseDesign.md)
    - [10.2 Data Consistency & Integrity](docs/DataHandlingDatabaseOptimization/ConsistencyIntegrityHandling.md)
    - [10.3 Query Optimization](docs/DataHandlingDatabaseOptimization/Optimization.md)
    - [10.4 Failure Handling & Data Recovery](docs/DataHandlingDatabaseOptimization/FailureAndRecoveryHandling.md)
11. [Internal Libraries & Shared Components](docs/InternalLibrariesSharedComponents/ProjectCoresLibraries.md)
12. [Technology Stack](docs/TechnologyStack/TechnologyStacks.md)
13. [Project Structure](docs/ProjectStructure/ProjectStructure.md)
14. [Installation & Local Development](docs/InstallationLocalDevelopment/LocalDevelopmentOverview.md)
15. [References & Technical Documentation](docs/ReferencesTechnicalDocumentation/ExtraReferences.md)

---

## 1. Overview

This project was independently undertaken as a personal engineering challenge to push beyond my existing technical capabilities, explore unfamiliar areas of software engineering, and confront complex problems I had never encountered before. It provided an opportunity to deepen my understanding through hands-on problem solving, architectural exploration, and the implementation of a complex financial transaction processing system from the ground up.

The system provides an integrated foundation for customer onboarding, account provisioning, multicurrency transaction processing, financial ledger management, and controlled transaction execution. It is designed around complex financial workflows involving same-currency transfers, foreign exchange operations, multi-leg transactions, internal transfers, and multi-stage approval processes.

Built (Primarily) with **Java, Spring Boot, and Spring WebFlux**, the system emphasizes financial integrity, execution consistency, concurrency safety, and controlled inter-service communication. Its transaction architecture includes immutable ledger entries, double-entry bookkeeping, accounting invariant validations, coordinated processing pipelines, and comprehensive transaction lifecycle management.

Rather than treating financial transactions as simple balance updates, the system models them as structured workflows with explicit validation, execution, accounting, cancellation, and reversal handling. This approach is intended to preserve financial traceability and maintain consistent accounting records across complex transaction scenarios.


## 2. System Architecture







