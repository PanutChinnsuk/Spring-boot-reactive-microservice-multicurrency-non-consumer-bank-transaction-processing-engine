package com.panut.centralbanking.transactionservice.integration.transaction.utils;

import com.panut.centralbanking.appcore.integrationtest.SeededDatabase;
import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import com.panut.centralbanking.transactionservice.api.service.account.data.related.AccountStatus;
import com.panut.centralbanking.transactionservice.api.service.account.response.GetAccountsInfoForTransactionResponse;
import com.panut.centralbanking.transactionservice.api.service.account.response.queryresult.AccountInfoForTransactionQueryResult;
import com.panut.centralbanking.transactionservice.api.service.fxRate.response.FxRateGetResponse;
import com.panut.centralbanking.transactionservice.api.service.fxRate.response.FxRateMultiGetExplictedResponse;
import com.panut.centralbanking.transactionservice.api.service.fxRate.response.FxRateMultiGetResponse;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;


public class DataBuilder {
    public static String account1 = SeededDatabase.ID_NORMAL_ACCOUNT_1;
    public static String account2 = SeededDatabase.ID_NORMAL_ACCOUNT_2;

    public static String emptyAccount1 = SeededDatabase.ID_EMPTY_ACCOUNT_1;
    public static String emptyAccount2 = SeededDatabase.ID_EMPTY_ACCOUNT_2;
    public static String emptyAccount3 = SeededDatabase.ID_EMPTY_ACCOUNT_3;
    public static String emptyAccount4 = SeededDatabase.ID_EMPTY_ACCOUNT_4;
    public static String emptyAccount5 = SeededDatabase.ID_EMPTY_ACCOUNT_5;
    public static String emptyAccount6 = SeededDatabase.ID_EMPTY_ACCOUNT_6;

    public static String internalAccount1 = SeededDatabase.ID_INTERNAL_ACCOUNT_1;
    public static String internalAccount2 = SeededDatabase.ID_INTERNAL_ACCOUNT_2;

    public static String fxTHB = SeededDatabase.ID_FX_RATE_USD_THB;
    public static String fxCAD = SeededDatabase.ID_FX_RATE_USD_CAD;
    public static String fxAED = SeededDatabase.ID_FX_RATE_USD_AED;

    public static GetAccountsInfoForTransactionResponse validAccountsInfo(Set<String> markedInternal,
                                                                          String... accountIds) {
        List<AccountInfoForTransactionQueryResult> queryResults = new ArrayList<>();

        Arrays.stream(accountIds).forEach(id -> {
            queryResults.add(
                    new AccountInfoForTransactionQueryResult(id,
                            CurrencyCode.getBaseCurrency(), AccountStatus.ACTIVE,
                            markedInternal.contains(id)
                    ? id : null)
            );
        });

        return new GetAccountsInfoForTransactionResponse(queryResults);
    }


    public static GetAccountsInfoForTransactionResponse validAccountsInfo() {
        List<AccountInfoForTransactionQueryResult> queryResults =
                List.of(
                        new AccountInfoForTransactionQueryResult(account1,
                                CurrencyCode.getBaseCurrency(), AccountStatus.ACTIVE,
                                null),
                        new AccountInfoForTransactionQueryResult(account2,
                                CurrencyCode.getBaseCurrency(), AccountStatus.ACTIVE,
                                null)
                );

        return new GetAccountsInfoForTransactionResponse(queryResults);
    }

    public static FxRateGetResponse latestConversion(CurrencyCode quouteCurrency) {
        return new FxRateGetResponse(account1,
                BigDecimal.valueOf(25),
                BigDecimal.valueOf(50),
                BigDecimal.valueOf(37.5),
                BigDecimal.valueOf(40),
                CurrencyCode.getBaseCurrency(),
                quouteCurrency,
                LocalDateTime.now());

    }

    public static FxRateGetResponse latestConversion() {
        return latestConversion(null);

    }

    public static FxRateMultiGetExplictedResponse singleMultiGetLatestConversions(CurrencyCode quote) {
        return new FxRateMultiGetExplictedResponse(
                Map.of(CurrencyCode.getBaseCurrency().name() +
                        quote.name(), latestConversion())
        );

    }

    public static FxRateMultiGetExplictedResponse multiGetLatestConversions(CurrencyCode quote1,
                                                                   CurrencyCode quote2,
                                                                   CurrencyCode quote3) {
        var base = CurrencyCode.getBaseCurrency();
        String baseString = base.name();
        String quote1String = quote1.name();
        String quote2String = quote2.name();
        String quote3String = quote3.name();

        return new FxRateMultiGetExplictedResponse(
                Map.of(baseString + quote1String, new FxRateGetResponse(fxCAD,
                                BigDecimal.valueOf(5.21),
                                BigDecimal.valueOf(10.95),
                                BigDecimal.valueOf(6.214),
                                BigDecimal.valueOf(7),
                                CurrencyCode.getBaseCurrency(),
                                quote1,
                                LocalDateTime.now()),
                        baseString + quote2String, latestConversion(quote2),

                        baseString + quote3String, new FxRateGetResponse(fxAED,
                                BigDecimal.valueOf(104.721),
                                BigDecimal.valueOf(155.125),
                                BigDecimal.valueOf(175.214),
                                BigDecimal.valueOf(180.251),
                                CurrencyCode.getBaseCurrency(),
                                quote3,
                                LocalDateTime.now()),

                        quote1String + quote2String, new FxRateGetResponse(fxAED,
                                BigDecimal.valueOf(50.25),
                                BigDecimal.valueOf(25.125),
                                BigDecimal.valueOf(16.214),
                                BigDecimal.valueOf(22.251),
                                quote1,
                                quote2,
                                LocalDateTime.now()),

                        quote2String + quote3String, new FxRateGetResponse(fxAED,
                                BigDecimal.valueOf(1565.5111),
                                BigDecimal.valueOf(1755.1511),
                                BigDecimal.valueOf(1966.2424),
                                BigDecimal.valueOf(2222.2190),
                                quote2,
                                quote3,
                                LocalDateTime.now())
                )
        );

    }

    public static FxRateMultiGetExplictedResponse multiGetLatestExplictedConversions(CurrencyCode base1,
                                                                            CurrencyCode base2,
                                                                            CurrencyCode quote1,
                                                                            CurrencyCode quote2) {
        return new FxRateMultiGetExplictedResponse(
                Map.of(
                        base1.name() + quote1.name(), new FxRateGetResponse(
                                fxCAD,
                                BigDecimal.valueOf(23.452),
                                BigDecimal.valueOf(25.621),
                                BigDecimal.valueOf(24.525),
                                BigDecimal.valueOf(25.231),
                                base1,
                                quote1,
                                LocalDateTime.now()),
                        base2.name() + quote2.name(), new FxRateGetResponse(
                                fxCAD,
                                BigDecimal.valueOf(1.22),
                                BigDecimal.valueOf(1.32),
                                BigDecimal.valueOf(1.29),
                                BigDecimal.valueOf(1.32),
                                base2,
                                quote2,
                                LocalDateTime.now())
                )

        );

    }


    public static GetAccountsInfoForTransactionResponse terminatedAccountsInfo() {
        List<AccountInfoForTransactionQueryResult> queryResults =
                List.of(
                        new AccountInfoForTransactionQueryResult(account1,
                                CurrencyCode.getBaseCurrency(), AccountStatus.ACTIVE,
                                null),
                        new AccountInfoForTransactionQueryResult(account2,
                                CurrencyCode.getBaseCurrency(), AccountStatus.TERMINATED,
                                null)
                );

        return new GetAccountsInfoForTransactionResponse(queryResults);
    }

    public static GetAccountsInfoForTransactionResponse differentCurrencyAccountsInfo() {
        List<AccountInfoForTransactionQueryResult> queryResults =
                List.of(
                        new AccountInfoForTransactionQueryResult(account1,
                                CurrencyCode.getBaseCurrency(), AccountStatus.ACTIVE,
                                null),
                        new AccountInfoForTransactionQueryResult(account2,
                                CurrencyCode.CAD, AccountStatus.ACTIVE,
                                null)
                );

        return new GetAccountsInfoForTransactionResponse(queryResults);
    }

}
