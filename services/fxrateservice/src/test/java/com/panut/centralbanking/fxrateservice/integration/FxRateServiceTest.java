package com.panut.centralbanking.fxrateservice.integration;


import com.panut.centralbanking.appcore.common.response.CommonResult;
import com.panut.centralbanking.appcore.exceptions.Conflicted;
import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import com.panut.centralbanking.fxrateservice.IntegrationDev;
import com.panut.centralbanking.fxrateservice.api.data.CurrencyPairData;
import com.panut.centralbanking.fxrateservice.api.request.FxRateCreateRequest;
import com.panut.centralbanking.fxrateservice.api.request.FxRateGetLatestRequest;
import com.panut.centralbanking.fxrateservice.api.request.FxRateMultiGetLatestRequest;
import com.panut.centralbanking.fxrateservice.api.response.FxRateCreatedResponse;
import com.panut.centralbanking.fxrateservice.api.response.FxRateGetResponse;
import com.panut.centralbanking.fxrateservice.application.service.FxRateService;
import com.panut.centralbanking.fxrateservice.infrastructure.repository.FxRateRepository;
import com.panut.centralbanking.fxrateservice.integration.isolation.FxRateISO;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class FxRateServiceTest implements IntegrationDev {
    @Autowired
    private FxRateService fxRateService;

    @Autowired
    private FxRateRepository fxRateRepository;

    @Autowired
    private FxRateISO iso;


    private List<String> fxRateIds = new ArrayList<>();

    @AfterAll
    public void cleanUp() {
        fxRateIds.forEach(id ->
                fxRateRepository.deleteById(id).block());
    }

    public FxRateCreateRequest fxRateCreateRequest() {
        FxRateCreateRequest r = new FxRateCreateRequest();
        r.setBaseCurrency(CurrencyCode.getBaseCurrency());
        r.setQuoteCurrency(CurrencyCode.THB);
        r.setBidRate(BigDecimal.ONE);
        r.setAskRate(BigDecimal.TWO);
        r.setTreasuryRate(BigDecimal.TWO);



        return r;
    }

    private void addId(CommonResult<FxRateCreatedResponse> r) {
        fxRateIds.add(r.getOptionalBody().getFxRateId());
    }


    @Test
    public void shouldGetLatest() {
        FxRateCreateRequest r = fxRateCreateRequest();

        if (!fxRateRepository.existsByBaseCurrencyAndQuoteCurrency(r.getBaseCurrency(),
                r.getQuoteCurrency()).block()) {
            addId(fxRateService.createFxRate(r).block());
        }

        FxRateGetResponse response = fxRateService
                .getLatest(new FxRateGetLatestRequest(r.getBaseCurrency(),
                        r.getQuoteCurrency())).block().getOptionalBody();
        Assertions.assertNotNull(response.getBidRate(), "bidrate");
        Assertions.assertNotNull(response.getAskRate(), "askrate");
        Assertions.assertNotNull(response.getMidRate(), "midrate");
        Assertions.assertNotNull(response.getTreasuryRate(), "treasuryrate");
        Assertions.assertNotNull(response.getBaseCurrency(), "base");
        Assertions.assertNotNull(response.getQuoteCurrency(), "quote");
    }

    @Test
    public void shouldGetMultiExplicted() {
        var fx1 = iso.fxRate(
                CurrencyCode.ANG,
                CurrencyCode.THB,
                LocalDateTime.now().plusDays(1)
        );

        var fx2 = iso.fxRate(
                CurrencyCode.CLF,
                CurrencyCode.USD,
                LocalDateTime.now().plusDays(3)
        );

        var result = fxRateService
                .multiGetLatestExplicted(
                        new FxRateMultiGetLatestRequest(
                                List.of(
                                        new CurrencyPairData(
                                                fx1.getBaseCurrency(),
                                                fx1.getQuoteCurrency()
                                        ),
                                        new CurrencyPairData(
                                                fx2.getBaseCurrency(),
                                                fx2.getQuoteCurrency()
                                        )
                                )
                        )
                ).block();

        var body = result.getOptionalBody();

        var from1 = body.getFxRateMap()
                .get(fx1.getBaseCurrency().name() + fx1.getQuoteCurrency().name());
        var from2 = body.getFxRateMap()
                .get(fx2.getBaseCurrency().name() + fx2.getQuoteCurrency().name());

        Assertions.assertNotNull(from1);
        Assertions.assertNotNull(from2);

        Assertions.assertEquals(fx1.getId(), from1.getFxRateId());
        Assertions.assertEquals(fx2.getId(), from2.getFxRateId());
    }

    @Test
    public void shouldConflict() {
        FxRateCreateRequest r = fxRateCreateRequest();

        Assertions.assertThrows(Conflicted.class, () -> {
            addId(fxRateService.createFxRate(r).block());
            addId(fxRateService.createFxRate(r).block());
        });
    }
}
