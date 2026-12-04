package com.panut.centralbanking.transactionservice.reactiveintegration;


import com.panut.centralbanking.transactionservice.IntegrationDevTest;
import com.panut.centralbanking.transactionservice.application.worker.WorkerService;
import com.panut.centralbanking.transactionservice.core.WorkerName;
import com.panut.centralbanking.transactionservice.infrastructure.repository.TransactionServiceWorkerRepository;
import com.panut.centralbanking.transactionservice.integration.transaction.isolation.WorkerISO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import reactor.test.StepVerifier;

public class WorkerTest implements IntegrationDevTest {
    @Autowired
    private TransactionServiceWorkerRepository repository;

    @Autowired
    private WorkerISO iso;

    @Autowired
    private WorkerService workerService;



    @Test
    public void shouldLocked() {
        iso.worker(WorkerName.TRANSACTION);
        var pre = repository.getWorker(WorkerName.TRANSACTION).block();

        StepVerifier.create(workerService.initWorker(WorkerName.TRANSACTION))
                .assertNext(worker -> {
                    Assertions.assertNotEquals(pre.getLastWorked(),
                            worker.getLastWorked());
                })
                .verifyComplete();
    }
}
