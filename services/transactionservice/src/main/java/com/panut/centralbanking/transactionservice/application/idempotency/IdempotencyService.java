package com.panut.centralbanking.transactionservice.application.idempotency;


import com.panut.centralbanking.appR2dbccore.idempotency.IdempotencyHelper;
import com.panut.centralbanking.appcore.common.response.CommonResult;
import com.panut.centralbanking.transactionservice.application.worker.WorkerService;
import com.panut.centralbanking.transactionservice.core.WorkerName;
import com.panut.centralbanking.transactionservice.infrastructure.model.idempotency.TransactionServiceIdempotency;
import com.panut.centralbanking.transactionservice.infrastructure.repository.TransactionServiceIdempotencyRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

@Service
public class IdempotencyService {
    private final TransactionServiceIdempotencyRepository repository;
    private final WorkerService workerService;
    private final ObjectMapper objectMapper = new ObjectMapper();


    public IdempotencyService(TransactionServiceIdempotencyRepository repository,
                              WorkerService workerService) {
        this.repository = repository;
        this.workerService = workerService;
    }

    private WorkerName usingWorker = WorkerName.IDEMPOTENCY;




    public Mono<Void> setIdempotency(final String idempotencyKey,
                                     final Object any) {
        return repository
                .save(TransactionServiceIdempotency.builder()
                        .idempotencyKey(idempotencyKey)
                        .content(IdempotencyHelper.objectToContent(any))
                        .build())
                .then();
    }


    public <T> Mono<CommonResult<T>> checkIdempotency(final String idempotencyKey,
                                        final Class<T> resultObject) {
        return repository.findById(idempotencyKey)
                .map(idem -> {
                    var response = IdempotencyHelper.
                            contentToObjectResponse(idem.getContent(),
                            resultObject);

                    return response;
                });
    }

    public <T> Mono<CommonResult<T>> checkIdempotencyWithWorker(final String idempotencyKey,
                                                      final Class<T> resultObject) {
        return workerService.initWorker(usingWorker)
                .then(checkIdempotency(idempotencyKey, resultObject));
    }

}
