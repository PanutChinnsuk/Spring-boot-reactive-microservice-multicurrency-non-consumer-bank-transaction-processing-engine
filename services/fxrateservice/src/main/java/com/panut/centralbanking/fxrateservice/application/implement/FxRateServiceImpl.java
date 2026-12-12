package com.panut.centralbanking.fxrateservice.application.implement;

import com.panut.centralbanking.appcore.common.response.CommonResult;
import com.panut.centralbanking.fxrateservice.api.request.FxRateCreateRequest;
import com.panut.centralbanking.fxrateservice.api.request.FxRateGetByIdRequest;
import com.panut.centralbanking.fxrateservice.api.request.FxRateGetLatestRequest;
import com.panut.centralbanking.fxrateservice.api.request.FxRateMultiGetLatestRequest;
import com.panut.centralbanking.fxrateservice.api.response.FxRateCreatedResponse;
import com.panut.centralbanking.fxrateservice.api.response.FxRateGetResponse;
import com.panut.centralbanking.fxrateservice.api.response.FxRateMultiGetExplictedResponse;
import com.panut.centralbanking.fxrateservice.api.response.FxRateMultiGetResponse;
import com.panut.centralbanking.fxrateservice.application.FxRateRepositoryManager;
import com.panut.centralbanking.fxrateservice.application.query.FxRateQuery;
import com.panut.centralbanking.fxrateservice.application.service.FxRateService;
import com.panut.centralbanking.fxrateservice.application.validate.FxRatePersistValidator;
import com.panut.centralbanking.fxrateservice.infrastructure.model.FxRate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
@Transactional(propagation = Propagation.REQUIRED)
public class FxRateServiceImpl implements FxRateService {
    private final FxRateRepositoryManager manager;
    private final FxRateQuery fxRateQuery;
    private final FxRatePersistValidator fxRatePersistValidator;

    public FxRateServiceImpl(FxRateRepositoryManager manager,
                             FxRateQuery fxRateQuery,
                             FxRatePersistValidator fxRatePersistValidator) {
        this.manager = manager;
        this.fxRateQuery = fxRateQuery;
        this.fxRatePersistValidator = fxRatePersistValidator;
    }

    @Override
    public Mono<CommonResult<FxRateCreatedResponse>> createFxRate(final FxRateCreateRequest r) {
        return fxRateQuery.findExistLatest(r.getBaseCurrency(), r.getQuoteCurrency())
                .doOnNext(a -> log.info("Find existing latest with lock to " +
                        "avoid concurrent issue."))
                .thenReturn(FxRate.builder()
                                .bidRate(r.getBidRate())
                                .askRate(r.getAskRate())
                                .treasuryRate(r.getTreasuryRate())
                                .baseCurrency(r.getBaseCurrency())
                                .quoteCurrency(r.getQuoteCurrency())
                                .build())
                .doOnNext(a -> log.info("Created unsaved FxRate."))
                .flatMap(fxRate -> fxRatePersistValidator
                        .safeAdd(fxRate)
                        .thenReturn(fxRate))
                .doOnNext(a -> log.info("Validate safe add."))
                .flatMap(fxRate -> manager.save(fxRate)
                        .thenReturn(FxRateCreatedResponse.toResponse(fxRate)))
                .doOnNext(a -> log.info("Saved and map to response."))
                .map(response -> new CommonResult<>(
                        "Successfully created fx rate.",
                        response
                ))
                .doOnSuccess(a ->
                        log.info("Successfully created fx rate."))
                .doOnError(error -> log.error(
                        "Failed to create fx rate, {}", error.getLocalizedMessage()));
    }

    @Override
    public Mono<CommonResult<FxRateGetResponse>> getLatest(final FxRateGetLatestRequest r) {
        return fxRateQuery
                .findLatest(r.getBaseCurrency(),
                        r.getQuoteCurrency())
                .map(FxRateGetResponse::toResponse)
                .map(response -> new CommonResult<FxRateGetResponse>(response))
                .doOnSuccess(a ->
                        log.info("Successfully get latest fx rate."))
                .doOnError(error ->
                        log.error("Failed to get latest fx rate, {}",
                                error.getLocalizedMessage()));
    }

    @Override
    public Mono<CommonResult<FxRateMultiGetResponse>> multiGetLatest(final FxRateMultiGetLatestRequest r) {
        return Flux.fromIterable(r.getCurrencyPairDataList())
                .flatMap(data -> {
                    return fxRateQuery.findLatest(data.getBaseCurrency(),
                            data.getQuoteCurrency());
                })
                .collectList()
                .map(list -> list.stream()
                        .map(fx -> FxRateGetResponse.toResponse(fx))
                        .collect(Collectors.toMap(
                                FxRateGetResponse::getQuoteCurrency,
                                Function.identity(),
                                (old,newFx)
                                        -> newFx
                        ))
                )
                .map(map ->
                        new FxRateMultiGetResponse(map))
                .map(response ->
                        new CommonResult<>("successfully multi get latest fx rates",
                                response)
                )
                .doOnSuccess(a ->
                        log.info("Successfully multi get latest fx rates."))
                .doOnError(error ->
                        log.error("Failed to multi get latest fx rates, {}",
                                error.getLocalizedMessage()));


    }
    @Override
    public Mono<CommonResult<FxRateMultiGetExplictedResponse>> multiGetLatestExplicted(final FxRateMultiGetLatestRequest r) {
        return Flux.fromIterable(r.getCurrencyPairDataList())
                .flatMap(data -> {
                    return fxRateQuery.findLatest(data.getBaseCurrency(),
                            data.getQuoteCurrency());
                })
                .collectList()
                .map(list -> list.stream()
                        .map(fx -> FxRateGetResponse.toResponse(fx))
                        .collect(Collectors.toMap(
                                fx -> fx.getBaseCurrency().name()
                                        + fx.getQuoteCurrency().name(),
                                Function.identity(),
                                (old,newFx)
                                        -> newFx
                        ))
                )
                .map(map ->
                        new FxRateMultiGetExplictedResponse(map))
                .map(response ->
                        new CommonResult<>("successfully multi get latest fx rates explicted",
                                response)
                )
                .doOnSuccess(a ->
                        log.info("Successfully multi get latest fx rates explicted."))
                .doOnError(error ->
                        log.error("Failed to multi get latest fx rates explicted, {}",
                                error.getLocalizedMessage()));


    }


    @Override
    public Mono<CommonResult<FxRateGetResponse>> getById(final FxRateGetByIdRequest r) {
        return fxRateQuery
                .findById(r.getFxRateId())
                .map(FxRateGetResponse::toResponse)
                .map(response -> new CommonResult<FxRateGetResponse>(response))
                .doOnSuccess(a ->
                        log.info("Successfully get fx rate by id."))
                .doOnError(error ->
                        log.error("Failed to get latest fx rate ny id, {}",
                                error.getLocalizedMessage()));
    }


}
