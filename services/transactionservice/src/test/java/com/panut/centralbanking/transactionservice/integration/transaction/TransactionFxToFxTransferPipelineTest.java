package com.panut.centralbanking.transactionservice.integration.transaction;

import com.panut.centralbanking.appcore.exceptions.BusinessException;
import com.panut.centralbanking.appcore.integrationtest.SeededDatabase;
import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import com.panut.centralbanking.transactionservice.IntegrationDevTest;
import com.panut.centralbanking.transactionservice.api.service.account.AccountServiceController;
import com.panut.centralbanking.transactionservice.api.service.account.request.GetAccountsInfoForTransactionRequest;
import com.panut.centralbanking.transactionservice.api.service.fxRate.FxRateServiceController;
import com.panut.centralbanking.transactionservice.api.service.fxRate.request.FxRateMultiGetLatestRequest;
import com.panut.centralbanking.transactionservice.api.service.fxRate.response.FxRateGetResponse;
import com.panut.centralbanking.transactionservice.application.calculations.conversions.FxRateCurrencyConversion;
import com.panut.centralbanking.transactionservice.application.transactions.contents.ContentService;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.FxToFxTransferPipeline;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.data.FxToFxTransferData;
import com.panut.centralbanking.transactionservice.core.FxDirection;
import com.panut.centralbanking.transactionservice.core.TransactionLineDirection;
import com.panut.centralbanking.transactionservice.integration.transaction.cleanrepo.RepositoryCleanUp;
import com.panut.centralbanking.transactionservice.integration.transaction.utils.DataBuilder;
import com.panut.centralbanking.transactionservice.integration.transaction.utils.FxDataBuilder;
import com.panut.centralbanking.transactionservice.testrepository.TransactionLineTestRepository;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.mockito.Mockito.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class TransactionFxToFxTransferPipelineTest implements IntegrationDevTest {
    @Autowired
    private FxToFxTransferPipeline fxToFxTransferPipeline;

    @Autowired
    private RepositoryCleanUp repositoryCleanUp;

    @MockitoSpyBean
    private AccountServiceController accountServiceController;

    @MockitoSpyBean
    private FxRateServiceController fxRateServiceController;

    @Autowired
    private ContentService contentService;

    @Autowired
    private TransactionLineTestRepository lineTestRepository;

    private List<String> transactionIds = new ArrayList<>();

    private BigDecimal baseForeignAmount = BigDecimal.valueOf(100);
    private String baseForeign = DataBuilder.account1;
    private String targetForeign = DataBuilder.account2;
    private String collector = DataBuilder.internalAccount1;
    private String clearing = DataBuilder.internalAccount2;

    private FxToFxTransferData fxToFxTransferData() {
        return new FxToFxTransferData(baseForeign, targetForeign, baseForeignAmount)
                .withCollectorAccountId(collector)
                .withClearingAccountId(clearing);
    }

    @AfterAll
    public void cleanUp() {
        repositoryCleanUp.hardCleanUp(transactionIds);
    }


    @Test
    public void shouldFxToFx() {
        CurrencyCode baseQuote = CurrencyCode.CAD;
        CurrencyCode quote = CurrencyCode.THB;
        CurrencyCode base = CurrencyCode.getBaseCurrency();

        var multiGetFxExplicted = DataBuilder.multiGetLatestExplictedConversions(baseQuote,
                base, quote, baseQuote);
        var accountsInfo = FxDataBuilder.foreignToForeign(baseQuote, quote);

        doReturn(Mono.just(multiGetFxExplicted))
                .when(fxRateServiceController)
                .multiGetLatestFxRateExplicted(any(FxRateMultiGetLatestRequest.class));
        doReturn(Mono.just(accountsInfo))
                .when(accountServiceController)
                .getAccountsInfoForTransaction(any(GetAccountsInfoForTransactionRequest.class));

        var data = fxToFxTransferData();

        var result = fxToFxTransferPipeline.fxToFx(data).block();
        transactionIds.add(result.getTransactionId());

        FxRateGetResponse baseQuoteToQuoteConversion = multiGetFxExplicted
                .getFxRate(baseQuote, quote);
        FxRateGetResponse quoteToBaseBack = multiGetFxExplicted
                .getFxRate(base, baseQuote);

        BigDecimal baseForeignToForeignExpected = FxRateCurrencyConversion
                .V1.multiply(baseForeignAmount, baseQuoteToQuoteConversion,
                        FxDirection.BID, quote);
        BigDecimal baseForeignToBaseBackExpected = FxRateCurrencyConversion
                .V1.divide(baseForeignAmount, quoteToBaseBack,
                        FxDirection.ASK);


        var line = lineTestRepository
                .findByTransactionId(result.getTransactionId()).collectList().block();

        Assertions.assertTrue(line.size() >= 5);

        var lineMap = line.stream().collect(Collectors.toMap(
                a -> a.getAccountId(),
                a -> a,
                (old, newLine) -> newLine
        ));

        var baseForeignLine = lineMap.get(baseForeign);
        var toForeignLine = lineMap.get(targetForeign);
        var collectorLine = lineMap.get(collector);


        Assertions.assertEquals(baseForeignToForeignExpected.setScale(SeededDatabase.DATABASE_DECIMAL_DIGITS),
                toForeignLine.getConvertedAmount(), "base fx to fx");

        Assertions.assertEquals(baseForeignAmount.setScale(SeededDatabase.DATABASE_DECIMAL_DIGITS),
                baseForeignLine.getConvertedAmount(), "base fx default");

        Assertions.assertEquals(baseForeignToBaseBackExpected.setScale(SeededDatabase.DATABASE_DECIMAL_DIGITS),
                collectorLine.getConvertedAmount(), "base fx back base");


        var contents = contentService.pull(result.getTransactionId()).block();

        var directions = contents.getMultiFxDirectionContents();
        var fxs = contents.getMultiFxContents();
        var currencies = contents.getMultiCurrencyContents();


        Assertions.assertNotNull(directions.get(baseForeignLine.getId()),
                "dir bf");
        Assertions.assertNotNull(directions.get(toForeignLine.getId()),
                "dir f");

        Assertions.assertNotNull(currencies.get(baseForeignLine.getId() +
                toForeignLine.getId()), "multi currency bf to f");
        Assertions.assertNotNull(currencies.get(baseForeignLine.getId() +
                collectorLine.getId()), "multi currency bf to b");

        Set<CurrencyCode> combinations = Set.of(
                baseQuote,
                quote,
                base
        );

        fxs.forEach(a -> {
            Assertions.assertTrue(combinations
                    .contains(a.getBaseCurrency()), "contain b");
            Assertions.assertTrue(combinations
                    .contains(a.getQuoteCurrency()), "contain f");
        });
    }


    @Test
    public void shouldThrowDueUsingBaseCurrency() {
        testThrowInvalidCurrency(CurrencyCode.getBaseCurrency(),
                CurrencyCode.AED);
    }

    @Test
    public void shouldThrowDueUsingBothBaseCurrency() {
        testThrowInvalidCurrency(CurrencyCode.getBaseCurrency(),
                CurrencyCode.getBaseCurrency());
    }

    @Test
    public void shouldThrowDueUsingSameForeignCurrency() {
        testThrowInvalidCurrency(CurrencyCode.THB,
                CurrencyCode.THB);
    }

    public void testThrowInvalidCurrency(CurrencyCode base,
                          CurrencyCode quote) {
        var accountsInfo = FxDataBuilder.foreignToForeign(base, quote);

        doReturn(Mono.just(accountsInfo))
                .when(accountServiceController)
                .getAccountsInfoForTransaction(any(GetAccountsInfoForTransactionRequest.class));

        var data = fxToFxTransferData();

        Assertions.assertThrows(BusinessException.class,()
        -> fxToFxTransferPipeline.fxToFx(data).block());



    }
}

