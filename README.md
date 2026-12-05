> **DISCLAIMER:** This project was developed after [Monolith Multicurrency Consumer Bank Transaction Processing Engine](https://github.com/PanutChinnsuk/Spring-boot-monolith-multicurrency-consumer-bank-transaction-processing-engine). It builds upon the knowledge and engineering experience gained from the earlier project while taking on the challenge of designing and implementing a substantially different system from the ground up. The newer project adopts a completely new approach to system design, architecture, and implementation, focusing on reactive programming, microservice architecture, non-consumer banking transaction processing, handling larger transaction workloads, and exploring greater scalability through distributed services. Both projects build upon the engineering experience gained from one another while maintaining independently designed and implemented architectures.


# Reactive Microservice Multicurrency Non-Consumer Bank Transaction Processing Engine

> **Note:** This project is under active development, and its documentation is being progressively written.

## Overview

This project was independently undertaken as a personal engineering challenge to push beyond my existing technical capabilities, explore unfamiliar areas of software engineering, and confront complex problems I had never encountered before. It provided an opportunity to deepen my understanding through hands-on problem solving, architectural exploration, and the implementation of a complex financial transaction processing system from the ground up.

The system provides an integrated foundation for customer onboarding, account provisioning, multicurrency transaction processing, financial ledger management, and controlled transaction execution. It is designed around complex financial workflows involving same-currency transfers, foreign exchange operations, multi-leg transactions, internal transfers, and multi-stage approval processes.

Built (Primarily) with **Java, Spring Boot, and Spring WebFlux**, the system emphasizes financial integrity, execution consistency, concurrency safety, and controlled inter-service communication. Its transaction architecture includes immutable ledger entries, double-entry bookkeeping, accounting invariant validations, coordinated processing pipelines, and comprehensive transaction lifecycle management.

Rather than treating financial transactions as simple balance updates, the system models them as structured workflows with explicit validation, execution, accounting, cancellation, and reversal handling. This approach is intended to preserve financial traceability and maintain consistent accounting records across complex transaction scenarios.





---

## Table of Contents


1. [Current Transfer Features](docs/CurrentImplementation/CurrentTransferFeatures.md)
2. [Customer & Account Registration Workflows](docs/CustomerCases/CustomerCaseOverview.md)
   - [2.1 B2B Customer Onboarding](docs/CustomerCases/B2BCustomerOnboarding.md)
   - [2.2 User Registration & Authorization](docs/CustomerCases/UserRegistrationAuthorization.md)
   - [2.3 Account Provisioning](docs/CustomerCases/AccountProvisioning.md)
3. [Financial Transaction System](docs/FinancialTransactionSystem/TransactionSystemOverview.md)
   - [3.1 Transaction Types](docs/FinancialTransactionSystem/TransactionTypes.md)
   - [3.2 Same-Currency Transfers](docs/FinancialTransactionSystem/SameCurrencyHandling.md)
   - [3.3 Foreign Exchange Operations](docs/FinancialTransactionSystem/ForeignExchangeHandling.md)
   - [3.4 Multi-Leg Transaction Processing](docs/FinancialTransactionSystem/MultiLegHandling.md)
   - [3.5 Transaction Approval & Execution](docs/FinancialTransactionSystem/ApprovalAndExecution.md)
4. [Transaction Processing Pipelines](docs/TransactionProcessingPipelines/PIpelinesOverview.md)
   - [4.1 Registration Pipeline](docs/TransactionProcessingPipelines/RegistrationPipeline.md)
   - [4.2 Validation Pipeline](docs/TransactionProcessingPipelines/ValidationPipeline.md)
   - [4.3 Transaction Creation Pipeline](docs/TransactionProcessingPipelines/TransactionCreationPipeline.md)
   - [4.4 Execution & Ledger Posting Pipeline](docs/TransactionProcessingPipelines/ExecutionLedgerPostingPipeline.md)
   - [4.5 Concurrency Control & Worker Coordination](docs/TransactionProcessingPipelines/ConcurrencyAndWorkers.md)
5. [Financial Ledger & Accounting](docs/FinancialLedgerAccounting/FinancialOverview.md)
   - [5.1 Double-Entry Bookkeeping](docs/FinancialLedgerAccounting/EntryBookkeepingHandling.md)
   - [5.2 Immutable Ledger Entries](docs/FinancialLedgerAccounting/LedgerEntries.md)
   - [5.3 Accounting Invariants & Ledger Balancing](docs/FinancialLedgerAccounting/InvariantAndBalancingHandling.md)
6. [Transaction Lifecycle Management](docs/TransactionLifecycleManagement/LifecycleOverview.md)
   - [6.1 Transaction State Management](docs/TransactionLifecycleManagement/TransactionStateHandling.md)
   - [6.2 Cancellation & Reversal Operations](docs/TransactionLifecycleManagement/ReversalCancellationHandling.md)
   - [6.3 Refund Processing](docs/TransactionLifecycleManagement/RefundHandling.md)
   - [6.4 Overdraft & Balance Shortfall Management](docs/TransactionLifecycleManagement/OverdraftHandling.md)
7. [Cross-Service Communication & Authorization](docs/CrossServiceCommunicationAuthorization/CrossServiceOverview.md)
   - [7.1 Service Identity Management](docs/CrossServiceCommunicationAuthorization/ServiceIndentityHandling.md)
   - [7.2 JWT-Based Service Authorization](docs/CrossServiceCommunicationAuthorization/JWTUsageImplementation.md)
   - [7.3 Controller-Level Access Enforcement](docs/CrossServiceCommunicationAuthorization/ControllerLevelAccessHandling.md)
8. [Data Handling & Database Optimization](docs/DataHandlingDatabaseOptimization/DataHandlingOverview.md)
   - [8.1 Database Design](docs/DataHandlingDatabaseOptimization/DatabaseDesign.md)
   - [8.2 Data Consistency & Integrity](docs/DataHandlingDatabaseOptimization/ConsistencyIntegrityHandling.md)
   - [8.3 Query Optimization](docs/DataHandlingDatabaseOptimization/Optimization.md)
   - [8.4 Failure Handling & Data Recovery](docs/DataHandlingDatabaseOptimization/FailureAndRecoveryHandling.md)
9. [Internal Libraries & Shared Components](docs/InternalLibrariesSharedComponents/ProjectCoresLibraries.md)
10. [Technology Stack](docs/TechnologyStack/TechnologyStacks.md)
11. [Project Structure](docs/ProjectStructure/ProjectStructure.md)
12. [Installation & Local Development](docs/InstallationLocalDevelopment/LocalDevelopmentOverview.md)
13. [References & Technical Documentation](docs/ReferencesTechnicalDocumentation/ExtraReferences.md)

---




