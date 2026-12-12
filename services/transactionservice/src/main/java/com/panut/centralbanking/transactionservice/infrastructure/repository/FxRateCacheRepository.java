package com.panut.centralbanking.transactionservice.infrastructure.repository;

import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import com.panut.centralbanking.transactionservice.api.service.fxRate.response.FxRateGetResponse;
import com.panut.centralbanking.transactionservice.infrastructure.model.cache.FxRateCache;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Set;

public interface FxRateCacheRepository extends
        ReactiveCrudRepository<FxRateCache, String> {


    @Query("""
            SELECT f.id AS fx_rate_id, f.bid_rate, f.ask_rate, f.mid_rate, f.treasury_rate,
            f.base_currency, f.quote_currency
            FROM transaction_fx_rate_service_fallback f
            WHERE f.base_currency = :baseCurrency AND
            f.quote_currency = :quoteCurrency AND
            f.cache_version = :cacheVersion AND
            f.expires_at > :currentTimestamp
            ORDER BY f.timestamp DESC LIMIT 1
            """)
    Flux<FxRateGetResponse> getLatestCache(@Param("baseCurrency")CurrencyCode baseCurrency,
                                           @Param("quoteCurrency")CurrencyCode quoteCurrency,
                                           @Param("cacheVersion") Long cacheVersion,
                                           @Param("currentTimestamp")LocalDateTime currentTimestamp);



    @Query("""
            SELECT f.id AS fx_rate_id, f.bid_rate, f.ask_rate, f.mid_rate, f.treasury_rate,
            f.base_currency, f.quote_currency
            FROM transaction_fx_rate_service_fallback f
            WHERE f.id = :id AND
            f.cache_version = :cacheVersion AND
            f.expires_at > :currentTimestamp
            ORDER BY f.timestamp DESC
            """)
    Mono<FxRateGetResponse> getLatestCacheById(@Param("id") String id,
                                               @Param("cacheVersion") Long cacheVersion,
                                               @Param("currentTimestamp")LocalDateTime currentTimestamp);



}
