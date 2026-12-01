> **DISCLAIMER:** This project was developed after [Monolith Multicurrency Consumer Bank Transaction Processing Engine](https://github.com/PanutChinnsuk/Spring-boot-monolith-multicurrency-consumer-bank-transaction-processing-engine). It builds upon the knowledge and engineering experience gained from the earlier project while taking on the challenge of designing and implementing a substantially different system from the ground up. The newer project adopts a completely new approach to system design, architecture, and implementation, focusing on reactive programming, microservice architecture, non-consumer banking transaction processing, handling larger transaction workloads, and exploring greater scalability through distributed services. Both projects build upon the engineering experience gained from one another while maintaining independently designed and implemented architectures.


# Reactive Microservice Multicurrency Non-Consumer Bank Transaction Processing Engine

---

## Table of Contents

1. [Overview](#1-overview)
2. [System Architecture](#2-system-architecture)
3. [Current Implemented Features](#3-current-implemented-features)
4. [Customer & Account Registration Workflows](#4-customer--account-registration-workflows)
   - [4.1 B2B Customer Onboarding](#41-b2b-customer-onboarding)
   - [4.2 User Registration & Authorization](#42-user-registration--authorization)
   - [4.3 Account Provisioning](#43-account-provisioning)
5. [Financial Transaction System](#5-financial-transaction-system)
   - [5.1 Transaction Types](#51-transaction-types)
   - [5.2 Same-Currency Transfers](#52-same-currency-transfers)
   - [5.3 Foreign Exchange Operations](#53-foreign-exchange-operations)
   - [5.4 Multi-Leg Transaction Processing](#54-multi-leg-transaction-processing)
   - [5.5 Transaction Approval & Execution](#55-transaction-approval--execution)
6. [Transaction Processing Pipelines](#6-transaction-processing-pipelines)
   - [6.1 Registration Pipeline](#61-registration-pipeline)
   - [6.2 Validation Pipeline](#62-validation-pipeline)
   - [6.3 Transaction Creation Pipeline](#63-transaction-creation-pipeline)
   - [6.4 Execution & Ledger Posting Pipeline](#64-execution--ledger-posting-pipeline)
   - [6.5 Concurrency Control & Worker Coordination](#65-concurrency-control--worker-coordination)
7. [Financial Ledger & Accounting](#7-financial-ledger--accounting)
   - [7.1 Double-Entry Bookkeeping](#71-double-entry-bookkeeping)
   - [7.2 Immutable Ledger Entries](#72-immutable-ledger-entries)
   - [7.3 Accounting Invariants & Ledger Balancing](#73-accounting-invariants--ledger-balancing)
8. [Transaction Lifecycle Management](#8-transaction-lifecycle-management)
   - [8.1 Transaction State Management](#81-transaction-state-management)
   - [8.2 Cancellation & Reversal Operations](#82-cancellation--reversal-operations)
   - [8.3 Refund Processing](#83-refund-processing)
   - [8.4 Overdraft & Balance Shortfall Management](#84-overdraft--balance-shortfall-management)
9. [Cross-Service Communication & Authorization](#9-cross-service-communication--authorization)
   - [9.1 Service Identity Management](#91-service-identity-management)
   - [9.2 JWT-Based Service Authorization](#92-jwt-based-service-authorization)
   - [9.3 Controller-Level Access Enforcement](#93-controller-level-access-enforcement)
10. [Data Handling & Database Optimization](#10-data-handling--database-optimization)
    - [10.1 Database Design](#101-database-design)
    - [10.2 Data Consistency & Integrity](#102-data-consistency--integrity)
    - [10.3 Query Optimization](#103-query-optimization)
    - [10.4 Failure Handling & Data Recovery](#104-failure-handling--data-recovery)
11. [Internal Libraries & Shared Components](#11-internal-libraries--shared-components)
12. [Technology Stack](#12-technology-stack)
13. [Project Structure](#13-project-structure)
14. [Installation & Local Development](#14-installation--local-development)
15. [References & Technical Documentation](#15-references--technical-documentation)

---

## 1. Overview

This project was independently undertaken as a personal engineering challenge to push beyond my existing technical capabilities, explore unfamiliar areas of software engineering, and confront complex problems I had never encountered before. It provided an opportunity to deepen my understanding through hands-on problem solving, architectural exploration, and the implementation of a complex financial transaction processing system from the ground up.

The system provides an integrated foundation for customer onboarding, account provisioning, multicurrency transaction processing, financial ledger management, and controlled transaction execution. It is designed around complex financial workflows involving same-currency transfers, foreign exchange operations, multi-leg transactions, internal transfers, and multi-stage approval processes.

Built (Primarily) with **Java, Spring Boot, and Spring WebFlux**, the system emphasizes financial integrity, execution consistency, concurrency safety, and controlled inter-service communication. Its transaction architecture includes immutable ledger entries, double-entry bookkeeping, accounting invariant validations, coordinated processing pipelines, and comprehensive transaction lifecycle management.

Rather than treating financial transactions as simple balance updates, the system models them as structured workflows with explicit validation, execution, accounting, cancellation, and reversal handling. This approach is intended to preserve financial traceability and maintain consistent accounting records across complex transaction scenarios.


## 2. System Architecture



## 3. Current Implemented Features



## 4. Customer & Account Registration Workflows

### 4.1 B2B Customer Onboarding



### 4.2 User Registration & Authorization


### 4.3 Account Provisioning


## 5. Financial Transaction System

### 5.1 Transaction Types



### 5.2 Same-Currency Transfers



### 5.3 Foreign Exchange Operations



### 5.4 Multi-Leg Transaction Processing



### 5.5 Transaction Approval & Execution


## 6. Transaction Processing Pipelines

### 6.1 Registration Pipeline



### 6.2 Validation Pipeline



### 6.3 Transaction Creation Pipeline



### 6.4 Execution & Ledger Posting Pipeline



### 6.5 Concurrency Control & Worker Coordination



## 7. Financial Ledger & Accounting

### 7.1 Double-Entry Bookkeeping



### 7.2 Immutable Ledger Entries


### 7.3 Accounting Invariants & Ledger Balancing



## 8. Transaction Lifecycle Management

### 8.1 Transaction State Management



### 8.2 Cancellation & Reversal Operations



### 8.3 Refund Processing



### 8.4 Overdraft & Balance Shortfall Management



## 9. Cross-Service Communication & Authorization

### 9.1 Service Identity Management



### 9.2 JWT-Based Service Authorization



### 9.3 Controller-Level Access Enforcement


## 10. Data Handling & Database Optimization

### 10.1 Database Design



### 10.2 Data Consistency & Integrity



### 10.3 Query Optimization


### 10.4 Failure Handling & Data Recovery



## 11. Internal Libraries & Shared Components



## 12. Technology Stack



## 13. Project Structure



## 14. Installation & Local Development



## 15. References & Technical Documentation





## Documentation Notes

- Document implemented behavior accurately; identify planned or experimental capabilities separately.
- Use diagrams where they clarify architecture, data relationships, or transaction workflows.
- Include representative examples while avoiding real customer data, credentials, secrets, and sensitive operational details.
- Explain important design decisions and trade-offs, not just what each component does.

