package com.panut.centralbanking.transactionservice.integration.transaction.manage;


import com.panut.centralbanking.transactionservice.IntegrationDevTest;
import com.panut.centralbanking.transactionservice.application.transactions.contents.multifxdirection.query.TransactionMultiFxDirectionContentQuery;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.manage.copy.TransactionCopyPipeline;
import com.panut.centralbanking.transactionservice.core.FxDirection;
import com.panut.centralbanking.transactionservice.core.TransactionStatus;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiFxDirectionContent;
import com.panut.centralbanking.transactionservice.infrastructure.repository.TransactionOverdraftContentRepository;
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
    private TransactionOverdraftContentRepository overdraftContentRepository;

    @Autowired
    private TransactionMultiFxContentTestRepository fxContentRepository;

    @Autowired
    private TransactionMultiFxDirectionContentTestRepository directionContentRepository;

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

    private List<String> overdraftContents(String transactionId) {
        return overdraftContentRepository.findByTransactionId(transactionId)
                .map(a -> a.getOverdraftId())
                .collectList().block();
    }

    private List<String> fxContents(String transactionId) {
        return fxContentRepository.findByTransactionId(transactionId)
                .map(a -> a.getFxRateId()).collectList().block();
    }


    private List<TransactionMultiFxDirectionContent> fxDirectionContents(String transactionId) {
        return directionContentRepository.findByTransactionId(transactionId)
                .collectList().block();
    }

    private void compareBoth(String original, String copy,
                             List<TransactionMultiFxDirectionContent> forcedOriginalMultiFxDirections) {
        transactionIds.add(copy);

        var tx = transactionTestRepository.findById(original).block();
        var tx2 = transactionTestRepository.findById(copy).block();

        var p = profileTestRepository.findById(original).block();
        var p2 = profileTestRepository.findById(copy).block();

        var lines = lineTestRepository.findByTransactionId(original).collectList().block();
        var lines2 = lineTestRepository.findByTransactionId(copy).collectMap(l ->
                        l.getAccountId(),
                Function.identity()).block();

        var ovd = overdraftContents(original);
        var ovd2 = overdraftContents(copy);

        var fx = fxContents(original);
        var fx2 = fxContents(copy);

        Assertions.assertEquals(tx.getTransactionType(),
                tx2.getTransactionType(), "tx type");
        Assertions.assertEquals(TransactionStatus.PENDING, tx2.getTransactionStatus());

        Assertions.assertEquals(p.getFxDirection(), p2.getFxDirection(), "p direct");
        Assertions.assertEquals(p.getReversedOfTransactionId(), p2.getReversedOfTransactionId(),
                "p reverse");
        Assertions.assertEquals(p.getFxRateId(), p2.getFxRateId(), "p fx rate id");

        lines.forEach(l -> {
            var match = lines2.get(l.getAccountId());

            Assertions.assertEquals(l.getBasedAmount(), match.getBasedAmount(), "base");
            Assertions.assertEquals(l.getConvertedAmount(), match.getConvertedAmount(), "conv");
            Assertions.assertEquals(l.getDirection(), match.getDirection(), "l direct");
            Assertions.assertEquals(l.getLedgerAccountId(), match.getLedgerAccountId(), "ledger");
        });


        Assertions.assertTrue(ovd2.containsAll(ovd), "ovd");
        Assertions.assertTrue(fx2.containsAll(fx), "fx");






        if (forcedOriginalMultiFxDirections != null) {
            var originalFxDirections = forcedOriginalMultiFxDirections;
            var copiedFxDirections = fxDirectionContents(copy);

            var ofLineIds = originalFxDirections.stream()
                    .map(a -> a.getTransactionLineId())
                    .toList();
            var ofLineIds2 = copiedFxDirections.stream()
                    .map(a -> a.getTransactionLineId())
                    .toList();

            var dir = originalFxDirections.stream()
                    .map(a -> a.getFxDirection())
                    .toList();
            var dir2 = copiedFxDirections.stream()
                    .map(a -> a.getFxDirection())
                    .toList();


            Assertions.assertTrue(!originalFxDirections.isEmpty(), "ori empty");
            Assertions.assertTrue(!copiedFxDirections.isEmpty(), "cop empty");
            Assertions.assertTrue(originalFxDirections.size() >= 2, "fx dir size");
            Assertions.assertTrue(copiedFxDirections.size() >= 2, "fx dir2 size");
            Assertions.assertEquals(originalFxDirections.size(), copiedFxDirections.size(),
                    "equal ori cop");

            Assertions.assertTrue(dir.size() >= 2, "fx dir");
            Assertions.assertTrue(dir2.size() >= 2, "fx dir2");


            ofLineIds.forEach(lineId -> {
                Assertions.assertTrue(!ofLineIds2.contains(lineId), "new line");
            });

            Assertions.assertTrue(dir.containsAll(dir2), "fx direct");
        }





    }

    @Test
    public void shouldCopyCommonCaseWithReversed() {
        var result = copyPipeline.copyTransaction(commonCaseWithReversedId).block();

        compareBoth(commonCaseWithReversedId, result.getTransactionId(),
                null);
    }

    @Test
    public void shouldCopyCommonCaseWithNoReversed() {
        var result = copyPipeline.copyTransaction(commonCaseWithNoReversedId).block();

        compareBoth(commonCaseWithNoReversedId, result.getTransactionId(),
                null);
    }

    @Test
    public void shouldCopyCommonCase() {
        var result = copyPipeline.copyTransaction(commonCaseId).block();

        compareBoth(commonCaseId, result.getTransactionId(),
                null);
    }

    @Test
    public void shouldCopyWorstCase() throws InterruptedException {
        var beforeZip = directionContentRepository
                .findByTransactionId(worstCaseId).collectList()
                .block();

        var result = copyPipeline.copyTransaction(worstCaseId).block();

        compareBoth(worstCaseId, result.getTransactionId(), beforeZip);
    }
}
