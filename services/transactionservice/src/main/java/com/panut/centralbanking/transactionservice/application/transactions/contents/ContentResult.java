package com.panut.centralbanking.transactionservice.application.transactions.contents;

import com.panut.centralbanking.appcore.exceptions.BusinessException;
import com.panut.centralbanking.appcore.util.MapValues;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.pre.AccountData;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiCurrencyContent;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiFxContent;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiFxDirectionContent;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionOverdraftContent;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

@Getter
@Slf4j
@NoArgsConstructor
public class ContentResult {
    private List<TransactionOverdraftContent> overdraftContents;

    private Map<String,TransactionMultiCurrencyContent> multiCurrencyContents;

    private List<TransactionMultiFxContent> multiFxContents;
    private Map<String, TransactionMultiFxDirectionContent> multiFxDirectionContents
            = new HashMap<>();


    private Map<String, String> objectIdentityHistory = new HashMap<>();

    private AtomicInteger appliedVersion = new AtomicInteger(0);


    public ContentResult(List<TransactionOverdraftContent> overdraftContents,
                         Map<String, TransactionMultiCurrencyContent> multiCurrencyContents,
                         List<TransactionMultiFxContent> multiFxContents,
                         Map<String, TransactionMultiFxDirectionContent> multiFxDirectionContents) {
        this.overdraftContents = overdraftContents;
        this.multiCurrencyContents = multiCurrencyContents;
        this.multiFxContents = multiFxContents;
        this.multiFxDirectionContents = multiFxDirectionContents;

        log.info("multiFxDirection map size {}", multiFxDirectionContents.size());
        log.info("multiCurrencyContents map size {}", multiCurrencyContents.size());


    }

    public boolean mustApplyChangeToMultiCurrencyContents() {
        return MapValues.hasValue(this.multiCurrencyContents);
    }

    public boolean mustApplyChangeToMultiFxDirectionContent() {
        return MapValues.hasValue(this.multiFxDirectionContents);
    }

    public void addObjectIdentityHistory(final String oldIdentity,
                                         final String newIdentity) {
        objectIdentityHistory.put(oldIdentity, newIdentity);
    }


    public void applyNewMultiCurrencyDestination(boolean reversed) {
        this.multiCurrencyContents
                .values()
                .forEach(ctn -> {
                    var fromLine = ctn.getFromTransactionLineId();
                    var toLine = ctn.getToTransactionLineId();

                    var newFrom = objectIdentityHistory.get(fromLine);
                    var newTo = objectIdentityHistory.get(toLine);

                    String key = fromLine + toLine;

                    var content = this.multiCurrencyContents.get(key);

                    Objects.requireNonNull(newFrom);
                    Objects.requireNonNull(newTo);
                    Objects.requireNonNull(content);


                    if (reversed)
                        content.newDestination(newTo, fromLine);
                    else
                        content.newDestination(newFrom, newTo);

                    log.info("Applying new destination, from {}, to {}, new from {}, to new {}",
                            fromLine, toLine, newFrom, newTo);

                    this.multiCurrencyContents.put(key, content);

                    appliedVersion.incrementAndGet();
                });
    }

    public void replacedMultiFxDirectionContentLineId(final String oldTransactionLineId,
                                                      final String newTransactionLineId) {
        var directionContent = multiFxDirectionContents.get(oldTransactionLineId);

        if (directionContent != null) {
            log.info("directionContent, old line id, {}",
                    directionContent.getTransactionLineId());
            directionContent
                    .withTransactionLineId(newTransactionLineId);

            log.info("directionContent, new line id, {}",
                    directionContent.getTransactionLineId());
            multiFxDirectionContents.put(oldTransactionLineId, directionContent);

            appliedVersion.incrementAndGet();
        }

    }

    public void validateVersion() {
        var totalVersion = multiFxDirectionContents.size()
                + multiCurrencyContents.size();

        if (appliedVersion.get() != totalVersion)
            throw new BusinessException("Applied version " + appliedVersion.get() +
                    " not equal to required version of " + totalVersion);

        log.info("passed ContentResult version validation");
    }




    public void mismatchValidation(final ContentResult another,
                                   final boolean sizeMandatory) {
        var fromOverdraft = this.overdraftContents;
        var fromMultiFx = this.multiFxContents;
        var fromMultiFxDirection = this.multiFxDirectionContents
                .values().stream().toList();
        var fromMultiCurrency = this.multiCurrencyContents
                .values().stream().toList();


        var anotherOverdraft = another.getOverdraftContents();
        var anotherMultiFx = another.getMultiFxContents();
        var anotherMultiFxDirection = another.getMultiFxDirectionContents()
                .values().stream().toList();
        var anotherMultiCurrency = another.getMultiCurrencyContents()
                .values().stream().toList();


        validateSize(fromOverdraft.size(), anotherOverdraft.size(), "Overdraft");
        validateSize(fromMultiFx.size(), anotherMultiFx.size(), "MultiFx");
        validateSize(fromMultiFxDirection.size(), anotherMultiFxDirection.size(), "MultiFxDirection");
        validateSize(fromMultiCurrency.size(), anotherMultiCurrency.size(), "MultiCurrency");

        validateContains(fromOverdraft, anotherOverdraft,
                TransactionOverdraftContent::getOverdraftId,
                "Overdraft", sizeMandatory, false);
        validateContains(fromMultiFx, anotherMultiFx,
                TransactionMultiFxContent::getFxRateId,
                "Overdraft", sizeMandatory, false);


        validateContains(fromMultiFxDirection, anotherMultiFxDirection,
                a -> a.getFxDirection().name(),
                "MultiFxDirection", sizeMandatory, false);

        validateContains(fromMultiCurrency, anotherMultiCurrency,
                a -> a.getFromCurrency().name(),
                "MultiCurrency (FromCurrency)", sizeMandatory, false);

        validateContains(fromMultiCurrency, anotherMultiCurrency,
                a -> a.getToCurrency().name(),
                "MultiCurrency (ToCurrency)", sizeMandatory, false);

        validateContains(fromMultiFxDirection, anotherMultiFxDirection,
                a -> a.getTransactionLineId(),
                "MultiFxDirectionLine", sizeMandatory, true);


        validateContains(fromMultiCurrency, anotherMultiCurrency,
                a -> a.getFromTransactionLineId(),
                "MultiCurrency (FromLine)", sizeMandatory, true);

        validateContains(fromMultiCurrency, anotherMultiCurrency,
                a -> a.getToTransactionLineId(),
                "MultiCurrency (ToLine)", sizeMandatory, true);



    }

    private void validateSize(int from, int another, String tag) {
        if (from != another)
            throw new BusinessException(tag + " content size mismatched.");
    }

    private <T> void validateContains(List<T> from,
                                      List<T> another,
                                      Function<T, String> getValue,
                                      String tag,
                                      boolean sizeMandatory,
                                      boolean notContainedEach) {
        var fromList = from.stream().map(getValue::apply)
                .toList();

        var anotherList = another.stream().map(getValue::apply)
                .toList();

        if (sizeMandatory) {
            var empty = fromList.isEmpty();
            var notEqual = fromList.size() != anotherList.size();

            if (empty)
                throw new BusinessException(tag + " content, comparing from, is empty.");
            if (notEqual)
                throw new BusinessException(tag + " content, comparing from size, is not equal.");
            log.info("validated size mandatory for ContentResult");
        }


        if (!notContainedEach && !fromList.containsAll(anotherList))
            throw new BusinessException(tag + " content have mismatched containing value.");


        if (notContainedEach)
            for (int i = 0; i < anotherList.size(); i++) {
                var fromAnother = anotherList.get(i);

                log.info("{}, validating not contained each, {}",tag, fromAnother);

                if (fromList.contains(fromAnother))
                    throw new BusinessException("fromList contained " + fromAnother +
                            " but not expecting.");
            }
    }





}
