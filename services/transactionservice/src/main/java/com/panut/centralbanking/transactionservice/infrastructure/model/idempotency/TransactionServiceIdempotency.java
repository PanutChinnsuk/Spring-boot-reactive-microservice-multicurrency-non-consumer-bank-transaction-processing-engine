package com.panut.centralbanking.transactionservice.infrastructure.model.idempotency;

import com.panut.centralbanking.appR2dbccore.persistence.UUIDBasedStringEntity;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;
import tools.jackson.databind.ObjectMapper;

@Table("transaction_service_idempotency")
@NoArgsConstructor
@Getter
public class TransactionServiceIdempotency extends UUIDBasedStringEntity {

    @Column("content")
    private String content;

    @Builder
    public TransactionServiceIdempotency(String idempotencyKey,
                                         String content) {
        this.content = content;

        setInsert(idempotencyKey);
    }
}
