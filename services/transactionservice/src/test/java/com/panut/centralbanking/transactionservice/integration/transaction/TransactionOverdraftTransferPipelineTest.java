package com.panut.centralbanking.transactionservice.integration.transaction;

import com.panut.centralbanking.transactionservice.IntegrationDevTest;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.OverdraftTransferPipeline;
import com.panut.centralbanking.transactionservice.integration.transaction.isolation.OverdraftContentISO;
import com.panut.centralbanking.transactionservice.testrepository.TransactionLineTestRepository;
import com.panut.centralbanking.transactionservice.testrepository.TransactionOverdraftContentTestRepository;
import com.panut.centralbanking.transactionservice.testrepository.TransactionProfileTestRepository;
import com.panut.centralbanking.transactionservice.testrepository.TransactionTestRepository;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class TransactionOverdraftTransferPipelineTest implements IntegrationDevTest {
    @Autowired
    private OverdraftContentISO iso;

    @Autowired
    private OverdraftTransferPipeline pipeline;

    @Autowired
    private TransactionTestRepository transactionTestRepository;

    @Autowired
    private TransactionLineTestRepository lineTestRepository;

    @Autowired
    private TransactionProfileTestRepository profileTestRepository;

    @Autowired
    private TransactionOverdraftContentTestRepository overdraftContentTestRepository;
}
