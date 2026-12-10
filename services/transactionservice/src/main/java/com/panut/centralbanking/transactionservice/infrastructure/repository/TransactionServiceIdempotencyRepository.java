package com.panut.centralbanking.transactionservice.infrastructure.repository;


import com.panut.centralbanking.transactionservice.infrastructure.model.idempotency.TransactionServiceIdempotency;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface TransactionServiceIdempotencyRepository extends
        ReactiveCrudRepository<TransactionServiceIdempotency, String> {
}
