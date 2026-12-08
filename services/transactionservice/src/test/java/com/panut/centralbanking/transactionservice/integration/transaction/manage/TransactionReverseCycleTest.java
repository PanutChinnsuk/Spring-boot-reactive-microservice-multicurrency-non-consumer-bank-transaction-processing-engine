package com.panut.centralbanking.transactionservice.integration.transaction.manage;


import com.panut.centralbanking.appcore.integrationtest.SeededDatabase;
import com.panut.centralbanking.transactionservice.IntegrationDevTest;
import com.panut.centralbanking.transactionservice.application.transactions.contents.ContentService;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.TransactionCreationPipelineResult;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.manage.TransactionManagePipelineResult;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.manage.reverse.TransactionReversePipeline;
import com.panut.centralbanking.transactionservice.infrastructure.model.TransactionLine;
import com.panut.centralbanking.transactionservice.integration.transaction.cleanrepo.RepositoryCleanUp;
import com.panut.centralbanking.transactionservice.integration.transaction.isolation.orchest.TransactionReverseCycleISO;
import com.panut.centralbanking.transactionservice.testrepository.TransactionLineTestRepository;
import com.panut.centralbanking.transactionservice.testrepository.TransactionOverdraftContentTestRepository;
import com.panut.centralbanking.transactionservice.testrepository.TransactionProfileTestRepository;
import com.panut.centralbanking.transactionservice.testrepository.TransactionTestRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class TransactionReverseCycleTest implements IntegrationDevTest {
    @Autowired
    private TransactionReversePipeline reversePipeline;

    @Autowired
    private RepositoryCleanUp cleanRepo;

    @Autowired
    private TransactionProfileTestRepository profileTestRepository;

    @Autowired
    private TransactionTestRepository  transactionTestRepository;

    @Autowired
    private TransactionLineTestRepository lineTestRepository;

    @Autowired
    private TransactionReverseCycleISO iso;

    @Autowired
    private ContentService contentService;

    private String settledTransactionId;
    private String settledTransactionWithFxRateId;
    private String worstCase;

    private List<String> transactionIds = new ArrayList<>();


    @AfterAll
    public void cleanUp() {
        cleanRepo.hardCleanUp(transactionIds);
    }

    @BeforeAll
    public void setUp() {
        settledTransactionId = iso.caseSettled().getId();
        settledTransactionWithFxRateId = iso.caseSettledWithFxRateId().getId();
        worstCase = iso.worstCase().getId();

        transactionIds.add(settledTransactionId);
        transactionIds.add(settledTransactionWithFxRateId);
        transactionIds.add(worstCase);
    }


    @Test
    public void shouldReverse() {
        test(settledTransactionId);


    }

    @Test
    public void shouldReverseWithSameFxRateId() {
        test(settledTransactionWithFxRateId);


    }


    @Test
    public void shouldReverseWithWorstCase() {
        var beforeZipResult =
                contentService.pull(worstCase).block();
        var result = test(worstCase);

        var reversed = contentService
                .pull(result.getTransactionId()).block();

        beforeZipResult.compare(reversed, true);


    }


    private BigDecimal getTotal(List<TransactionLine> lines,
                                Predicate<TransactionLine> predicate) {
        var total = lines.stream()
                .filter(predicate)
                .map(TransactionLine::getConvertedAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return total;
    }

    private TransactionManagePipelineResult test(String settledTransactionId) {
        List<TransactionLine> child = lineTestRepository
                .findByTransactionId(settledTransactionId)
                .collectList()
                .block();

        var profile = profileTestRepository.findById(settledTransactionId).block();

        var totalCredit = getTotal(child,
                t -> t.getDirection().isCreditSide());
        var totalDebit = getTotal(child,
                t -> t.getDirection().isDebitSide());

        var justClearingCredit = getTotal(child,
                t -> t.getDirection().isClearingCredit());
        var justClearingDebit = getTotal(child,
                t -> t.getDirection().isClearingDebit());

        Assertions.assertTrue(totalCredit.signum() > 0, "cred");
        Assertions.assertTrue(totalDebit.signum() > 0, "deb");
        Assertions.assertTrue(justClearingCredit.signum() > 0, "cl cred");
        Assertions.assertTrue(justClearingDebit.signum() > 0, "cl deb");


        var result = reversePipeline
                .reverse(settledTransactionId).block();
        var newTransactionId = result.getTransactionId();

        List<TransactionLine> newChild = lineTestRepository
                .findByTransactionId(newTransactionId)
                .collectList()
                .block();
        var newProfile = profileTestRepository.findById(newTransactionId).block();


        transactionIds.add(newTransactionId);

        var newCredit = getTotal(newChild,
                t -> t.getDirection().isCreditSide());
        var newDebit = getTotal(newChild,
                t -> t.getDirection().isDebitSide());


        Assertions.assertEquals(totalCredit, newDebit, "cred new deb");
        Assertions.assertEquals(totalDebit, newCredit, "deb new cred");
        Assertions.assertEquals(newProfile.getReversedOfTransactionId(), settledTransactionId);
        Assertions.assertEquals(newProfile.getFxDirection(), profile.getFxDirection());


        if (profile.getFxRateId() != null) {

            Assertions.assertEquals(newProfile.getReversedOfTransactionId(),
                    settledTransactionId);
        }

        return result;
    }



}
