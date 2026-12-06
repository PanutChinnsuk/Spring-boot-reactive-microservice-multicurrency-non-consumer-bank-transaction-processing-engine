package com.panut.centralbanking.accountservice.infrastructure.model;

import com.panut.centralbanking.accountservice.api.data.AccountOverdraftCreateData;
import com.panut.centralbanking.accountservice.core.BalanceChangeType;
import com.panut.centralbanking.accountservice.core.BalanceImpact;
import com.panut.centralbanking.appR2dbccore.persistence.VersionedUUIDStringEntity;
import com.panut.centralbanking.appcore.exceptions.SystemMisused;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Table("account_balances")
@NoArgsConstructor
@Getter
public class AccountBalance extends VersionedUUIDStringEntity {
    @Column("balance")
    private BigDecimal balance;

    @Column("reserve")
    private BigDecimal reserve;

    @Column("ledger")
    private BigDecimal ledger;

    @Column("overdrafted")
    private BigDecimal overdrafted;


    @Builder
    public AccountBalance(String accountId,
                          BigDecimal balance) {
        this.balance = balance;
        this.reserve = BigDecimal.ZERO;
        this.overdrafted = BigDecimal.ZERO;
        this.ledger = balance.add(reserve);
        setInsert(accountId);
    }

    public boolean compare(final AccountBalance another) {
        boolean balanceMatched = this.balance
                .equals(another.getBalance());
        boolean reserveMatched = this.reserve
                .equals(another.getReserve());
        boolean overdraftedMatched = this.overdrafted
                .equals(another.getOverdrafted());
        boolean ledgerMatched = this.ledger
                .equals(another.getLedger());

        return balanceMatched &&
                reserveMatched &&
                overdraftedMatched &&
                ledgerMatched;
    }

    public boolean comparedNew(final AccountBalance another) {
        boolean versionMatched = this.getNextVersion()
                .equals(another.getVersion());


        return compare(another) && versionMatched;

    }

    public String getAccountId() {
        return getId();
    }

    public BigDecimal getAvailableFromType(final BalanceChangeType type) {
        return switch (type) {
            case BALANCE -> this.balance;
            case RESERVE -> this.reserve;
            default -> throw new SystemMisused("Balance change type not " +
                    "allowed in getAvailableFromType");
        };
    }

    private AccountOverdraftCreateData createOverdraft(final BigDecimal amount,
                                 final AccountBalanceChange change,
                                 final List<AccountOverdraftCreateData>
                                 possibleOverdrafts,
                                 final String accountId,
                                 final BalanceChangeType type) {
        BigDecimal available = getAvailableFromType(type);

        BigDecimal overdrafted = amount.subtract(available);
        String transactionId = change.getTransactionId();

        var overdraftData = AccountOverdraftCreateData
                .createDefault(accountId, overdrafted, transactionId,
                        change.getTransactionLineId());
        addOverdraftedSimple(overdrafted);

        deductSimple(available, type);

        return overdraftData;
    }

    public List<AccountOverdraftCreateData> orchest(final List<AccountBalanceChange> changes,
                                                        final String accountId) {
        List<AccountOverdraftCreateData> possibleOverdrafts
                = new ArrayList<>();

        changes.forEach(change -> {

            log.info("asc order account balance change orchest {}", change
                    .getBalanceImpact().getAscendingPriority());

            var type = change.getBalanceChangeType();
            var amount = change.getAmount();
            var isOverdraftCycle = type.equals(BalanceChangeType.OVERDRAFTED);
            var isDeduct = change.getBalanceImpact().equals(BalanceImpact.DEDUCT);
            var isAdd = change.getBalanceImpact().equals(BalanceImpact.ADD);

            if (isDeduct && !isOverdraftCycle) {
                boolean isBalanceType = type.equals(BalanceChangeType.BALANCE);
                boolean isReserveType = type.equals(BalanceChangeType.RESERVE);

                boolean isOverdrafted = (isBalanceType && !canDeductBalance(amount)) ||
                        (isReserveType && !canDeductReserve(amount));


                if (isOverdrafted) {

                   var overdraftData = createOverdraft(amount, change, possibleOverdrafts,
                           accountId, type);
                   possibleOverdrafts.add(overdraftData);

                    log.info("Account balance orchest, is overdrafted amount {}",
                            overdraftData.getAmount());
                }else {
                    deductSimple(amount, type);
                }

            }

            //self reminder: seperate cycle in the future
            if (isAdd && !isOverdraftCycle)
                addSimple(amount, type);

            if (isDeduct && isOverdraftCycle)
                deductOverdraftedSimple(amount);

            if (isAdd && isOverdraftCycle)
                addOverdraftedSimple(amount);

        });




        return possibleOverdrafts;
    }

    public List<AccountOverdraftCreateData> orchestWithOverdraftContext(final List<AccountBalanceChange> fromWithOverdraftContext,
                                  final Map<String, AccountOverdraft> overdraftMap,
                                  final String accountId) {
        List<AccountOverdraftCreateData> possibleRollbackOverdrafts =
                new ArrayList<>();

        fromWithOverdraftContext.forEach(record -> {
            if (record.getBalanceImpact().add()) {
                var possibleRollback = addOverdrafted(record, overdraftMap, accountId);

                if (possibleRollback != null) {
                    possibleRollbackOverdrafts.add(possibleRollback);
                }
            }


            if (record.getBalanceImpact().deduct())
                deductOverdrafted(record, overdraftMap, accountId);
        });

        return possibleRollbackOverdrafts;

    }

    public void deductOverdrafted(final AccountBalanceChange change,
                               final Map<String, AccountOverdraft> overdraftMap,
                               final String accountId) {

        BigDecimal amount = change.getAmount();
        log.info("deductOverdrafted amount: {}",
                amount);


        if (!change.hasOverdraftChangeContext()) {
            log.info("deductOverdrafted has no context");

            deductOverdraftedSimple(change.getAmount());
            return;
        }
        log.info("deductOverdrafted has context");


        var ctx = change.getOverdraftChangeContext();
        List<String> accountOverdraftIds = ctx.getAccountOverdraftIds();
        log.info("deductOverdrafted accountOverdraftIds elements, {}",
                accountOverdraftIds);


        for (int accountOverdraftIndex = 0;
             accountOverdraftIndex < accountOverdraftIds.size();
             accountOverdraftIndex++) {

            String overdraftId = accountOverdraftIds.get(accountOverdraftIndex);
            var overdraft = overdraftMap.get(overdraftId);
            BigDecimal clearing = amount;

            log.info("deductOverdrafted amount: {}, on index: {}",
                    clearing, accountOverdraftIndex);

            if (clearing.signum() <= 0) {
                log.info("deductOverdrafted amount is less " +
                        "or equal zero, skipping the rest");
                continue;
            }


            if (overdraft == null) {
                log.info("deductOverdrafted overdraft record is null, clearing amount: {}",
                        amount);
                amount = clearing.subtract(clearing);
                deductOverdraftedSimple(clearing);

                continue;
            }


            BigDecimal totalUnpaid = overdraft.getAmount()
                    .subtract(overdraft.getPaid());
            BigDecimal beforePaid = overdraft.getPaid();

            log.info("total unpaid: {}", totalUnpaid);
            log.info("before paid: {}", beforePaid);

            if (clearing.compareTo(totalUnpaid) > 0) {
                amount = clearing.subtract(totalUnpaid);
                overdraft.paid(totalUnpaid);
                log.info("clearing is greater than total unpaid");

            }else {
                amount = clearing.subtract(clearing);
                overdraft.paid(clearing);
                log.info("clearing is lesser or equal to total unpaid");
            }

            BigDecimal totalPaid = overdraft.getPaid().subtract(beforePaid);
            deductOverdraftedSimple(totalPaid);

            log.info("total paid: {}", totalPaid);
            log.info("after paid: {}", overdraft.getPaid());

        }


        BigDecimal overpaid = amount;
        if (overpaid.signum() > 0) {
            log.info("overpaid: {}", overpaid);
            log.info("overpaid is greater than 0, refunded without calling deductOverdraftedSimple");
            addSimple(overpaid, BalanceChangeType.BALANCE);
        }


    }

    public AccountOverdraftCreateData addOverdrafted(final AccountBalanceChange change,
                                final Map<String, AccountOverdraft> overdraftMap,
                                final String accountId) {

        BigDecimal amount = change.getAmount();
        log.info("addOverdrafted amount: {}", amount);

        if (!change.hasOverdraftChangeContext()) {
            log.info("addOverdrafted has no context");

            addOverdraftedSimple(change.getAmount());
            return null;
        }
        log.info("addOverdrafted has context");


        var ctx = change.getOverdraftChangeContext();
        List<String> accountOverdraftIds = ctx.getAccountOverdraftIds();
        log.info("addOverdrafted accountOverdraftIds size, {}",
                accountOverdraftIds);


        for (int accountOverdraftIndex = 0;
             accountOverdraftIndex < accountOverdraftIds.size();
             accountOverdraftIndex++) {

            String overdraftId = accountOverdraftIds.get(accountOverdraftIndex);
            var overdraft = overdraftMap.get(overdraftId);
            BigDecimal adding = amount;
            log.info("addOverdrafted amount: {}, on index: {}",
                    adding, accountOverdraftIndex);

            if (adding.signum() <= 0) {
                log.info("adding amount is less " +
                        "or equal zero, skipping the rest");
                continue;
            }


            if (overdraft == null) {
                amount = adding.subtract(adding);
                addOverdraftedSimple(adding);
                log.info("addOverdrafted overdraft record is null, adding amount: {}",
                        amount);
                continue;
            }

            BigDecimal beforeAdding = overdraft.getPaid();
            BigDecimal totalPaid = overdraft.getPaid();
            log.info("total paid: {}", totalPaid);
            log.info("before adding: {}", beforeAdding);

            if (adding.compareTo(totalPaid) > 0) {
                amount = adding.subtract(totalPaid);
                overdraft.unpaid(totalPaid);
                log.info("adding is greater than total paid");

            }else {
                amount = adding.subtract(adding);
                overdraft.unpaid(adding);
                log.info("adding is lesser or equal to total paid");
            }

            BigDecimal totalAdded = beforeAdding.subtract(overdraft.getPaid());
            addOverdraftedSimple(totalAdded);

            log.info("total added: {}", totalAdded);
            log.info("after added: {}", overdraft.getPaid());

        }


        BigDecimal leftover = amount;

        if (leftover.signum() > 0) {
            log.info("leftover: {}", leftover);
            log.info("leftover is greater than 0, initing a new overdrafted");

           return AccountOverdraftCreateData.createDefault(
                   accountId,
                   leftover,
                   change.getTransactionId(),
                   change.getTransactionLineId()
           );
        }

        return null;
    }




    public void addOverdraftedSimple(final BigDecimal amount) {
        this.overdrafted = this.overdrafted.add(amount);
        deductLedgerSimple(amount);
    }

    public void deductOverdraftedSimple(final BigDecimal amount) {
        log.info("called deductOverdraftedSimple, due to no overdraft context");
        BigDecimal clearing = amount;

        if (amount.compareTo(this.overdrafted) > 0) {

            clearing = this.overdrafted;

            BigDecimal refund = amount.subtract(overdrafted);
            addSimple(refund, BalanceChangeType.BALANCE);

            log.info("Overdraft deducting amount is greater than original, refunded, {}",
                    refund);

        }
        log.info("final overdraft clearing amount, {}", clearing);

        this.overdrafted = this.overdrafted.subtract(clearing);


        addLedgerSimple(clearing);
    }

    public void addLedgerSimple(final BigDecimal amount) {
        this.ledger = this.ledger.add(amount);
    }

    public void deductLedgerSimple(final BigDecimal amount) {
        this.ledger = this.ledger.subtract(amount);
    }

    public void addSimple(final BigDecimal amount,
                                    final BalanceChangeType type) {
        preventModifyingOverdrafted(type);

        if (type.equals(BalanceChangeType.BALANCE)) this.balance = this.balance.add(amount);
        if (type.equals(BalanceChangeType.RESERVE)) this.reserve = this.reserve.add(amount);
        addLedgerSimple(amount);


        preventNegative();
    }

    public void deductSimple(final BigDecimal amount,
                          final BalanceChangeType type) {
        preventModifyingOverdrafted(type);

        if (type.equals(BalanceChangeType.BALANCE)) this.balance = this.balance.subtract(amount);
        if (type.equals(BalanceChangeType.RESERVE)) this.reserve = this.reserve.subtract(amount);
        deductLedgerSimple(amount);

        preventNegative();
    }




    private boolean canDeductBalance(final BigDecimal amount) {
        return this.balance.compareTo(amount) >= 0;
    }

    private boolean canDeductReserve(final BigDecimal amount) {
        return this.reserve.compareTo(amount) >= 0;
    }

    private void preventNegative() {
        if (this.balance.signum() < 0)
            throw new IllegalStateException("Account balance can't be negative.");
        if (this.reserve.signum() < 0)
            throw new IllegalStateException("Account reserve can't be negative.");
    }

    private void preventModifyingOverdrafted(final BalanceChangeType type) {
        if (type.equals(BalanceChangeType.OVERDRAFTED))
            throw new SystemMisused("Modifying overdraft can't be use in this operation.");
    }

}
