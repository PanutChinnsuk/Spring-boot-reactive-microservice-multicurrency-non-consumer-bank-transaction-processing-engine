package com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data;

import com.panut.centralbanking.appcore.util.ListValues;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionOverdraftContent;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class TransactionOverdraftContext {
    private List<TransactionOverdraftContent> contents;



    public boolean hasContents() {
        return ListValues.hasValue(contents);
    }
}
