package com.panut.centralbanking.transactionservice.integration.transaction;

import com.panut.centralbanking.appcore.exceptions.NotFound;
import com.panut.centralbanking.appcore.integrationtest.SeededDatabase;
import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import com.panut.centralbanking.transactionservice.IntegrationDevTest;
import com.panut.centralbanking.transactionservice.api.service.account.AccountServiceController;
import com.panut.centralbanking.transactionservice.api.service.account.request.GetAccountsInfoForTransactionRequest;
import com.panut.centralbanking.transactionservice.api.service.account.response.GetAccountsInfoForTransactionResponse;
import com.panut.centralbanking.transactionservice.api.service.fxRate.FxRateServiceController;
import com.panut.centralbanking.transactionservice.api.service.fxRate.request.FxRateGetByIdRequest;
import com.panut.centralbanking.transactionservice.api.service.fxRate.request.FxRateGetLatestRequest;
import com.panut.centralbanking.transactionservice.api.service.fxRate.request.FxRateMultiGetLatestRequest;
import com.panut.centralbanking.transactionservice.api.service.internalaccount.InternalAccountQueryServiceController;
import com.panut.centralbanking.transactionservice.api.service.internalaccount.response.GetFxInternalAccountResponse;
import com.panut.centralbanking.transactionservice.application.ledgeraccount.LedgerCode;
import com.panut.centralbanking.transactionservice.application.transactions.contents.multifxdirection.query.TransactionMultiFxDirectionContentQuery;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.OverdraftTransferPipeline;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.data.OverdraftTransferData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.TransactionCreationPipelineResult;
import com.panut.centralbanking.transactionservice.core.FxDirection;
import com.panut.centralbanking.transactionservice.core.TransactionLineDirection;
import com.panut.centralbanking.transactionservice.core.TransactionType;
import com.panut.centralbanking.transactionservice.infrastructure.model.TransactionLine;
import com.panut.centralbanking.transactionservice.infrastructure.model.TransactionProfile;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiFxDirectionContent;
import com.panut.centralbanking.transactionservice.integration.transaction.cleanrepo.RepositoryCleanUp;
import com.panut.centralbanking.transactionservice.integration.transaction.isolation.OverdraftContentISO;
import com.panut.centralbanking.transactionservice.integration.transaction.isolation.orchest.OverdraftTransferPipelineISO;
import com.panut.centralbanking.transactionservice.integration.transaction.isolation.orchest.values.OverdraftTransferPipelineValues;
import com.panut.centralbanking.transactionservice.integration.transaction.utils.DataBuilder;
import com.panut.centralbanking.transactionservice.integration.transaction.utils.FxDataBuilder;
import com.panut.centralbanking.transactionservice.testrepository.TransactionLineTestRepository;
import com.panut.centralbanking.transactionservice.testrepository.TransactionOverdraftContentTestRepository;
import com.panut.centralbanking.transactionservice.testrepository.TransactionProfileTestRepository;
import com.panut.centralbanking.transactionservice.testrepository.TransactionTestRepository;
import org.junit.jupiter.api.*;
import org.mockito.internal.verification.Times;
import org.mockito.verification.VerificationMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.mockito.Mockito.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class TransactionOverdraftTransferPipelineTest implements IntegrationDevTest {
    @Autowired
    private OverdraftTransferPipelineISO iso;

    @Autowired
    private OverdraftTransferPipeline pipeline;

    @Autowired
    private TransactionTestRepository transactionTestRepository;

    @Autowired
    private TransactionLineTestRepository lineTestRepository;

    @Autowired
    private TransactionProfileTestRepository profileTestRepository;

    @Autowired
    private RepositoryCleanUp cleanRepo;

    @Autowired
    private TransactionOverdraftContentTestRepository overdraftContentTestRepository;

    @MockitoSpyBean
    private AccountServiceController accountServiceController;

    @MockitoSpyBean
    private FxRateServiceController fxRateServiceController;

    @MockitoSpyBean
    private InternalAccountQueryServiceController internalAccController;

    @MockitoSpyBean
    private TransactionMultiFxDirectionContentQuery contentDirectionQuery;

    private String payingAccount = DataBuilder.account1;
    private String collectorAccount = DataBuilder.internalAccount1;
    private String clearingAccount = DataBuilder.internalAccount2;
    private Set<String> markedInternal = Set.of(collectorAccount, clearingAccount);
    private CurrencyCode quoteCurrency = CurrencyCode.THB;

    private BigDecimal amount = BigDecimal.TEN.setScale(SeededDatabase.DATABASE_DECIMAL_DIGITS);
    private List<String> transactionIds = new ArrayList<>();

    private TransactionProfile caseProfileWithFxId;
    private TransactionProfile caseProfileWithNoFxId;
    private TransactionMultiFxDirectionContent caseProfileMultiFxDirection;
    private TransactionMultiFxDirectionContent caseProfileMultiFxDirectionButNotFound;
    private OverdraftTransferPipelineValues caseProfileManyFxMultiFxDirection;
    private OverdraftTransferPipelineValues caseProfileManyFxMultiFxDirectionButNotFound;

    private TransactionLine getMyLine(String accountId,
                                      List<TransactionLine> lines) {
        return lines.stream().filter(
                a ->
                        a.getAccountId().equals(accountId)
        ).toList().getFirst();
    }

    private void validateOverdraftTransactionState(String transactionId) {
        var tx = transactionTestRepository.findById(transactionId).block();
        var lines = lineTestRepository.findByTransactionId(transactionId).collectList()
                .block();

        Assertions.assertEquals(TransactionType.OVERDRAFT_PAYMENT,
                tx.getTransactionType(), "tx type");

        lines.forEach(line -> {
            if (line.getAccountId().equals(payingAccount)) {
                Assertions.assertEquals(TransactionLineDirection.DEBIT_OVERDRAFT,
                        line.getDirection());

                Assertions.assertEquals(amount, line.getConvertedAmount());
            }else {
                var isDebitOvd = line.getDirection().equals(
                        TransactionLineDirection.DEBIT_OVERDRAFT);
                var isCreditOvd = line.getDirection().equals(
                        TransactionLineDirection.CREDIT_OVERDRAFT);
                Assertions.assertTrue(!isCreditOvd && !isDebitOvd,
                        "non paying");
            }



        });

    }

    private void validateProfileState(String transactionId,
                                       FxDirection expectingDirection,
                                       String expectingFxRateId,
                                      boolean fx) {
        var profile = profileTestRepository.findById(transactionId).block();

        Assertions.assertEquals(expectingDirection, profile.getFxDirection(), "dir");


        if (expectingFxRateId != null)
            Assertions.assertEquals(expectingFxRateId, profile.getFxRateId(), "fx rate id");


        if (fx)
            Assertions.assertNotNull(profile.getFxRateId());
        else
            Assertions.assertNull(profile.getFxRateId());
    }

    private OverdraftTransferData overdraftTransferData() {
        var data = new OverdraftTransferData(payingAccount,
                collectorAccount,
                amount)
                .withLedgerCode(LedgerCode.COMMON_TRANSFER);

        return data;
    }

    private void doesCalledFxControllerById(int times) {
        verify(fxRateServiceController, times(times))
                .getById(any(FxRateGetByIdRequest.class));
    }

    private void doesCalledFxController(int times) {
        verify(fxRateServiceController, times(times))
                .getLatestFxRate(any(FxRateGetLatestRequest.class));

        verify(fxRateServiceController, times(0))
                .multiGetLatestFxRate(any(FxRateMultiGetLatestRequest.class));
    }

    private void returnAccountInfo(GetAccountsInfoForTransactionResponse info) {
        doReturn(Mono.just(info))
                .when(accountServiceController)
                .getAccountsInfoForTransaction(any(
                        GetAccountsInfoForTransactionRequest.class
                ));
    }

    private void returnLatestConversion() {
        var lc = DataBuilder.latestConversion();

        doReturn(Mono.just(lc))
                .when(fxRateServiceController)
                .getLatestFxRate(any(
                        FxRateGetLatestRequest.class
                ));

        doReturn(Mono.just(lc))
                .when(fxRateServiceController)
                .getById(any(
                        FxRateGetByIdRequest.class
                ));
    }

    private void returnInternalClearingAccounts() {
        GetFxInternalAccountResponse response =
                new GetFxInternalAccountResponse(clearingAccount, clearingAccount);

        doReturn(Mono.just(response))
                .when(internalAccController)
                .getFxInternalAccounts();
    }

    private void doesReturnMultiFxDirectionQuery() {
        doAnswer(a -> {
            var result = a.callRealMethod();
            Assertions.assertNotNull(result);

            return result;
        }).when(contentDirectionQuery)
                .getWithLine(anyString(), anyString());
    }

    private void doesCalledMultiFxDirectionQuery(int times) {
        verify(contentDirectionQuery, times(times))
                .getWithLine(anyString()
                , anyString());


    }




    @BeforeAll
    public void setUp() {
        caseProfileWithFxId = iso.caseTxWithFxRateId();
        caseProfileWithNoFxId = iso.caseTxWithNoFxRateId();
        caseProfileMultiFxDirection = iso.caseTxWithMultiDirection(payingAccount,
                FxDirection.ASK);

        caseProfileMultiFxDirectionButNotFound = iso.caseTxWithMultiDirection(clearingAccount,
                FxDirection.BID);

        caseProfileManyFxMultiFxDirection = iso.caseTxWithMultiFxAndMultiDirection(
                payingAccount,
                FxDirection.MID,
                quoteCurrency);
        caseProfileManyFxMultiFxDirectionButNotFound = iso.caseTxWithMultiFxAndMultiDirection(
                payingAccount,
                FxDirection.ASK,
                null);

        transactionIds.add(caseProfileWithFxId.getId());
        transactionIds.add(caseProfileWithNoFxId.getId());
        transactionIds.add(caseProfileMultiFxDirection.getTransactionId());
        transactionIds.add(caseProfileMultiFxDirectionButNotFound.getTransactionId());
        transactionIds.add(caseProfileManyFxMultiFxDirection.fxDirectionContent()
                .getTransactionId());
        transactionIds.add(caseProfileManyFxMultiFxDirectionButNotFound.fxDirectionContent()
                .getTransactionId());
    }

    @AfterAll
    public void cleanUp() {
        cleanRepo.hardCleanUp(transactionIds);
    }







    private void includeTransactionId(TransactionCreationPipelineResult result,
                                      FxDirection expectingDirection,
                                      String expectingFxRateId,
                                      boolean fx) {
        transactionIds.add(result.getTransactionId());

        validateOverdraftTransactionState(result.getTransactionId());
        validateProfileState(result.getTransactionId(), expectingDirection,
                expectingFxRateId, fx);
    }

    @Test
    public void caseNonForeign() {
        returnAccountInfo(DataBuilder.validAccountsInfo(markedInternal,payingAccount,
                collectorAccount));

        var result = pipeline
                .transferOverdraft(overdraftTransferData())
                        .block();

        doesCalledFxControllerById(0);
        doesCalledFxController(0);

        includeTransactionId(result, FxDirection.NONE, null,
                false);


    }

    @Test
    public void caseForeignButProvidedNothing() {

        returnAccountInfo(FxDataBuilder.foreignPayOverdraft(quoteCurrency));
        returnLatestConversion();
        returnInternalClearingAccounts();

        var result = pipeline
                .transferOverdraft(overdraftTransferData())
                .block();

        doesCalledFxControllerById(0);
        doesCalledFxController(1);

        includeTransactionId(result, FxDirection.TREASURY, null,
                true);

    }


    @Test
    public void caseForeignProvidedProfileWithFxRateId() {
        caseNonMultiWithProfile(caseProfileWithFxId);

        doesCalledFxControllerById(1);
        doesCalledFxController(0);
    }

    @Test
    public void caseForeignProvidedProfileWithNoFxRateId() {
        caseNonMultiWithProfile(caseProfileWithNoFxId);

        doesCalledFxControllerById(0);
        doesCalledFxController(1);
    }

    @Test
    public void caseForeignMultiFxDirectionProvided() {
        doesReturnMultiFxDirectionQuery();

        caseMultiWithProfile(caseProfileMultiFxDirection, null,
                 caseProfileMultiFxDirection.getFxDirection());

        doesCalledFxControllerById(0);
        doesCalledFxController(1);
        doesCalledMultiFxDirectionQuery(1);
    }

    @Test
    public void caseForeignMultiFxDirectionProvidedButNotFound() {

        caseMultiWithProfile(caseProfileMultiFxDirectionButNotFound, null,
                FxDirection.TREASURY);

        doesCalledFxControllerById(0);
        doesCalledFxController(1);
    }

    @Test
    public void caseForeignMultiFxAndDirection() {
        doesReturnMultiFxDirectionQuery();

        var direction = caseProfileManyFxMultiFxDirection.fxDirectionContent();
        var fx = caseProfileManyFxMultiFxDirection.fxContent();

        caseMultiWithProfile(direction,
                fx.getFxRateId(),
                direction.getFxDirection());

        doesCalledFxControllerById(1);
        doesCalledFxController(1);
    }

    @Test
    public void caseForeignMultiFxAndDirectionButNotFound() {
        doesReturnMultiFxDirectionQuery();

        var direction = caseProfileManyFxMultiFxDirectionButNotFound.fxDirectionContent();
        var fx = caseProfileManyFxMultiFxDirectionButNotFound.fxContent();

        caseMultiWithProfile(direction,
                fx.getFxRateId(),
                direction.getFxDirection());

        doesCalledFxControllerById(0);
        doesCalledFxController(1);
    }





    private void caseMultiWithProfile(TransactionMultiFxDirectionContent content,
                                      String expectingFxRateId,
                                      FxDirection expectingFxDirection) {
        returnAccountInfo(FxDataBuilder.foreignPayOverdraft(quoteCurrency));
        returnLatestConversion();
        returnInternalClearingAccounts();

        var data = overdraftTransferData();
        data.setPossibleOfTransactionId(content.getTransactionId());
        data.setPossibleTransactionLineId(content.getTransactionLineId());

        Assertions.assertEquals(data.getPossibleTransactionLineId(),
                content.getTransactionLineId());

        var result = pipeline
                .transferOverdraft(data)
                .block();

        includeTransactionId(result, expectingFxDirection,
                expectingFxRateId, true);

    }


    private void caseNonMultiWithProfile(TransactionProfile profile) {
        returnAccountInfo(FxDataBuilder.foreignPayOverdraft(quoteCurrency));
        returnLatestConversion();
        returnInternalClearingAccounts();

        var data = overdraftTransferData();
        data.setPossibleOfTransactionId(profile.getId());

        var result = pipeline
                .transferOverdraft(data)
                .block();

        includeTransactionId(result, profile.getFxDirection(),
                profile.getFxRateId(), true);

    }




}
