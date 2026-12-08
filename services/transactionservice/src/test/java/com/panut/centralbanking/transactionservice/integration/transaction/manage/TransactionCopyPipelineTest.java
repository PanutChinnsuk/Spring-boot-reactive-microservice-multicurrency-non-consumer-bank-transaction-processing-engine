package com.panut.centralbanking.transactionservice.integration.transaction.manage;


import com.panut.centralbanking.transactionservice.IntegrationDevTest;
import com.panut.centralbanking.transactionservice.application.transactions.contents.ContentService;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.manage.copy.TransactionCopyPipeline;
import com.panut.centralbanking.transactionservice.core.TransactionStatus;
import com.panut.centralbanking.transactionservice.integration.transaction.cleanrepo.RepositoryCleanUp;
import com.panut.centralbanking.transactionservice.integration.transaction.isolation.orchest.TransactionCopyPipelineISO;
import com.panut.centralbanking.transactionservice.testrepository.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class TransactionCopyPipelineTest implements IntegrationDevTest {
    @Autowired
    private TransactionCopyPipeline copyPipeline;

    @Autowired
    private TransactionCopyPipelineISO iso;

    @Autowired
    private RepositoryCleanUp cleanRepo;

    @Autowired
    private TransactionTestRepository transactionTestRepository;

    @Autowired
    private TransactionProfileTestRepository profileTestRepository;

    @Autowired
    private TransactionLineTestRepository lineTestRepository;

    @Autowired
    private ContentService contentService;

    private String commonCaseWithReversedId;
    private String commonCaseWithNoReversedId;
    private String commonCaseId;
    private String worstCaseId;

    private List<String> transactionIds = new ArrayList<>();


    @BeforeAll
    public void setUp() {
        var commonCaseWithReversed = iso.commonCaseWithReversed();
        var commonCaseWithNoReversed = iso.commonCaseWithNoReversed();
        var commonCase = iso.commonCase();
        var worstCase = iso.worstCase();




        transactionIds.add(commonCaseWithReversed.getId());
        transactionIds.add(commonCaseWithNoReversed.getId());
        transactionIds.add(commonCase.getId());
        transactionIds.add(worstCase.getId());

        commonCaseWithReversedId = commonCaseWithReversed.getId();
        commonCaseWithNoReversedId = commonCaseWithNoReversed.getId();
        commonCaseId = commonCase.getId();
        worstCaseId = worstCase.getId();

    }

    @AfterAll
    public void cleanUp() {
        cleanRepo.hardCleanUp(transactionIds);
    }



    private void compareBoth(String original, String copy) {
        transactionIds.add(copy);

        var tx = transactionTestRepository.findById(original).block();
        var tx2 = transactionTestRepository.findById(copy).block();

        var p = profileTestRepository.findById(original).block();
        var p2 = profileTestRepository.findById(copy).block();

        var lines = lineTestRepository.findByTransactionId(original).collectList().block();
        var lines2 = lineTestRepository.findByTransactionId(copy).collectMap(l ->
                        l.getAccountId(),
                Function.identity()).block();

        Assertions.assertEquals(tx.getTransactionType(),
                tx2.getTransactionType(), "tx type");
        Assertions.assertEquals(TransactionStatus.PENDING, tx2.getTransactionStatus());

        Assertions.assertEquals(p.getFxDirection(), p2.getFxDirection(), "p direct");
        Assertions.assertEquals(p.getReversedOfTransactionId(), p2.getReversedOfTransactionId(),
                "p reverse");
        Assertions.assertEquals(p.getFxRateId(), p2.getFxRateId(), "p fx rate id");

        Assertions.assertTrue(!lines.isEmpty());
        lines.forEach(l -> {
            var match = lines2.get(l.getAccountId());

            Assertions.assertEquals(l.getBasedAmount(), match.getBasedAmount(), "base");
            Assertions.assertEquals(l.getConvertedAmount(), match.getConvertedAmount(), "conv");
            Assertions.assertEquals(l.getDirection(), match.getDirection(), "l direct");
            Assertions.assertEquals(l.getLedgerAccountId(), match.getLedgerAccountId(), "ledger");
        });


    }

    @Test
    public void shouldCopyCommonCaseWithReversed() {
        var result = copyPipeline.copyTransaction(commonCaseWithReversedId).block();

        compareBoth(commonCaseWithReversedId, result.getTransactionId());
    }

    @Test
    public void shouldCopyCommonCaseWithNoReversed() {
        var result = copyPipeline.copyTransaction(commonCaseWithNoReversedId).block();

        compareBoth(commonCaseWithNoReversedId, result.getTransactionId());
    }

    @Test
    public void shouldCopyCommonCase() {
        var result = copyPipeline.copyTransaction(commonCaseId).block();

        compareBoth(commonCaseId, result.getTransactionId());
    }

    @Test
    public void shouldCopyWorstCase() throws InterruptedException {
        var beforeResult = contentService.pull(worstCaseId).block();

        var result = copyPipeline.copyTransaction(worstCaseId).block();

        compareBoth(worstCaseId, result.getTransactionId());

        var afterResult = contentService.pull(result.getTransactionId()).block();

        Assertions.assertDoesNotThrow(() ->
                beforeResult.mismatchValidation(afterResult, true));
    }
}
