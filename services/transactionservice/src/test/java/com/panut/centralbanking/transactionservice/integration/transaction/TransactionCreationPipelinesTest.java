package com.panut.centralbanking.transactionservice.integration.transaction;

import com.panut.centralbanking.appcore.exceptions.SystemMisused;
import com.panut.centralbanking.appcore.integrationtest.SeededDatabase;
import com.panut.centralbanking.transactionservice.IntegrationDevTest;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.TransactionCreationPipelineResult;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.TransactionRegisterPipeline;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.pre.AccountData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.pre.FxRateData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.pre.PreTransactionRegisterData;
import com.panut.centralbanking.transactionservice.core.TransactionLineDirection;
import com.panut.centralbanking.transactionservice.core.TransactionStatus;
import com.panut.centralbanking.transactionservice.core.TransactionType;
import com.panut.centralbanking.transactionservice.integration.transaction.cleanrepo.RepositoryCleanUp;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;


@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class TransactionCreationPipelinesTest implements IntegrationDevTest {
    @Autowired
    private TransactionRegisterPipeline transactionRegisterPipeline;

    @Autowired
    private RepositoryCleanUp cleanRepo;


    private List<String> transactionIds = new ArrayList<>();

    @AfterAll
    public void cleanUp() {
        cleanRepo.hardCleanUp(transactionIds);
    }

    public AccountData accountData1() {
        return new AccountData(SeededDatabase.ID_NORMAL_ACCOUNT_1, BigDecimal.ONE, BigDecimal.ONE,
                SeededDatabase.ID_NORMAL_ACCOUNT_1, TransactionLineDirection.CREDIT,
                null, null);
    }

    public AccountData accountData2() {
        return new AccountData(SeededDatabase.ID_NORMAL_ACCOUNT_2, BigDecimal.ONE, BigDecimal.ONE,
                SeededDatabase.ID_NORMAL_ACCOUNT_1, TransactionLineDirection.DEBIT,
                null, null);
    }

    public List<AccountData> validAccountDatas() {
        return List.of(
                accountData1(),
                accountData2()
        );
    }

    public List<AccountData> unsatisfiedAccountDatas() {
        return List.of(
                accountData1()
        );
    }

    public List<AccountData> unbalancedAccountDatas() {
        return List.of(
                accountData1(),
                accountData1(),
                accountData2()
        );
    }


    public PreTransactionRegisterData preTransactionRegisterData(List<AccountData> accountDatas) {
        return new PreTransactionRegisterData(TransactionType.TRANSFER,
                accountDatas,
                FxRateData.empty());
    }

    @Test
    public void shouldCreateByDefault() {
        TransactionCreationPipelineResult result =
                transactionRegisterPipeline.register(preTransactionRegisterData(validAccountDatas()))
                        .block();

        Assertions.assertEquals(TransactionStatus.PENDING,
                result.getTransactionStatus());
        transactionIds.add(result.getTransactionId());

    }

    @Test
    public void shouldThrowForUnsatisfiedLines() {
        Assertions.assertThrows(SystemMisused.class,
                () -> transactionRegisterPipeline.register(
                        preTransactionRegisterData(unsatisfiedAccountDatas())
                ).block());
    }

    @Test
    public void shouldThrowForUnbalancedLines() {
        Assertions.assertThrows(SystemMisused.class,
                () -> transactionRegisterPipeline.register(
                        preTransactionRegisterData(unbalancedAccountDatas())
                ).block());
    }


}
