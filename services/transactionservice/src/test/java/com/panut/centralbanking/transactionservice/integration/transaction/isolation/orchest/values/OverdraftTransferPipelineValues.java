package com.panut.centralbanking.transactionservice.integration.transaction.isolation.orchest.values;

import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiFxContent;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiFxDirectionContent;

public record OverdraftTransferPipelineValues(TransactionMultiFxDirectionContent fxDirectionContent,
                                              TransactionMultiFxContent fxContent) {
}
