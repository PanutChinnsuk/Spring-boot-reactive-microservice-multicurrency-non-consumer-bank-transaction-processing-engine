package com.panut.centralbanking.transactionservice.infrastructure.model.cache;

import com.panut.centralbanking.appR2dbccore.persistence.UUIDBasedStringEntity;
import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import com.panut.centralbanking.transactionservice.api.service.fxRate.response.FxRateGetResponse;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Table("transaction_fx_rate_service_fallback")
@Getter
@NoArgsConstructor
public class FxRateCache extends UUIDBasedStringEntity {
    @Column("base_currency")
    private CurrencyCode baseCurrency;

    @Column("quote_currency")
    private CurrencyCode quoteCurrency;

    @Column("bid_rate")
    private BigDecimal bidRate;

    @Column("ask_rate")
    private BigDecimal askRate;

    @Column("mid_rate")
    private BigDecimal midRate;

    @Column("treasury_rate")
    private BigDecimal treasuryRate;

    @Column("timestamp")
    private LocalDateTime timestamp;

    @Column("cache_version")
    private Long cacheVersion;

    @Column("expires_at")
    private LocalDateTime expiresAt;


    @Builder
    public FxRateCache(FxRateGetResponse from,
                       Long cacheVersion,
                       LocalDateTime expiresAt) {

        this.baseCurrency = from.getBaseCurrency();
        this.quoteCurrency = from.getQuoteCurrency();
        this.bidRate = from.getBidRate();
        this.askRate = from.getAskRate();
        this.midRate = from.getMidRate();
        this.treasuryRate = from.getTreasuryRate();
        this.timestamp = from.getTimestamp();
        this.cacheVersion = cacheVersion;
        this.expiresAt = expiresAt;
        setInsert(from.getFxRateId());
    }


}
