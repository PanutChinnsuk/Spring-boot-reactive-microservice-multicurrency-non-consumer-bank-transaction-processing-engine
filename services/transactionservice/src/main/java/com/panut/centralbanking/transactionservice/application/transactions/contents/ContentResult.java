package com.panut.centralbanking.transactionservice.application.transactions.contents;

import com.panut.centralbanking.appR2dbccore.persistence.UUIDBasedStringEntity;
import com.panut.centralbanking.appcore.exceptions.BusinessException;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiCurrencyContent;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiFxContent;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiFxDirectionContent;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionOverdraftContent;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

@Data
@Slf4j
@AllArgsConstructor
@NoArgsConstructor
public class ContentResult {
    private List<TransactionOverdraftContent> overdraftContents;
    private List<TransactionMultiCurrencyContent> multiCurrencyContents;
    private List<TransactionMultiFxContent> multiFxContents;
    private Map<String, TransactionMultiFxDirectionContent> multiFxDirectionContents
            = new HashMap<>();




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
        }
    }



    public void compare(final ContentResult another,
                        final boolean sizeMandatory) {
        var fromOverdraft = this.overdraftContents;
        var fromMultiFx = this.multiFxContents;
        var fromMultiFxDirection = this.multiFxDirectionContents
                .values().stream().toList();
        var fromMultiCurrency = this.multiCurrencyContents;


        var anotherOverdraft = another.getOverdraftContents();
        var anotherMultiFx = another.getMultiFxContents();
        var anotherMultiFxDirection = another.getMultiFxDirectionContents()
                .values().stream().toList();
        var anotherMultiCurrency = another.getMultiCurrencyContents();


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

                log.info("validating not contained each, {}", fromAnother);

                if (fromList.contains(fromAnother))
                    throw new BusinessException("fromList contained " + fromAnother +
                            " but not expecting.");
            }
    }





}
