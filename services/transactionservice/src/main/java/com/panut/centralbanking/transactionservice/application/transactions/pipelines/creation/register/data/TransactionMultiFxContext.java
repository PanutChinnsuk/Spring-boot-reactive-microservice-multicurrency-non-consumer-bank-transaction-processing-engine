package com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data;

import com.panut.centralbanking.appcore.util.ListValues;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiFxContent;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiFxDirectionContent;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.kafka.shaded.com.google.protobuf.ListValue;

import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class TransactionMultiFxContext {
    private List<TransactionMultiFxContent> contents;
    private List<TransactionMultiFxDirectionContent> directionContents;


    public boolean hasContents() {
        return ListValues.hasValue(contents);
    }

    public boolean hasDirectionContents() {
        return ListValues.hasValue(directionContents);
    }
}
