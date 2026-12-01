package com.panut.centralbanking.transactionservice.application.transactions.line;

import com.panut.centralbanking.appR2dbccore.query.SqlAppender;
import com.panut.centralbanking.appcore.exceptions.CriticalFailureException;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.create.data.TransactionLineCreateData;
import com.panut.centralbanking.transactionservice.infrastructure.model.Transaction;
import com.panut.centralbanking.transactionservice.infrastructure.model.TransactionLine;

import io.r2dbc.spi.ConnectionFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.r2dbc.connection.ConnectionFactoryUtils;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
@Slf4j
public class TransactionLineConnectionFactory {
    private final DatabaseClient databaseClient;
    private final ConnectionFactory connectionFactory;

    public TransactionLineConnectionFactory(DatabaseClient databaseClient,
                                            ConnectionFactory connectionFactory) {
        this.databaseClient = databaseClient;
        this.connectionFactory = connectionFactory;
    }



    public Mono<List<TransactionLine>> multiRowInsert(final Transaction transaction,
                                     final List<TransactionLineCreateData> datas) {
        return databaseClient.inConnection(conn -> {
            var lines = datas.stream()
                    .map(data -> TransactionLine.builder()
                            .identity(data.getIdentity())
                            .transactionId(transaction.getId())
                            .accountId(data.getAccountId())
                            .basedAmount(data.getBasedAmount())
                            .convertedAmount(data.getConvertedAmount())
                            .ledgerAccountId(data.getLedgerAccountId())
                            .direction(data.getDirection())
                            .build()
                    ).toList();


            int size = lines.size();

            var sql = new StringBuilder("""
                    INSERT INTO transaction_lines (id, transaction_id, account_id,
                           direction, based_amount, converted_amount, ledger_account_id)
                    VALUES 
                    """);
            var appendingValue = "(?,?,?,?,?,?,?)";

            DatabaseClient.GenericExecuteSpec statement =
                    databaseClient.sql(
                            SqlAppender.multiRowInsert(size, sql, appendingValue)
                    );

            log.info("built multirow insert for transaction lines.");

            int bindingIndex = 0;

            for (int i = 0; i < size; i++) {
                var line = lines.get(i);

                log.info("binding value for transaction line id: {}", line.getId());

               statement = statement.bind(bindingIndex++, line.getId())
                       .bind(bindingIndex++, line.getTransactionId())
                       .bind(bindingIndex++, line.getAccountId())
                       .bind(bindingIndex++, line.getDirection())
                       .bind(bindingIndex++, line.getBasedAmount())
                       .bind(bindingIndex++, line.getConvertedAmount())
                       .bind(bindingIndex++, line.getLedgerAccountId());

            }



            return statement
                    .fetch()
                    .rowsUpdated()
                    .map(row -> {

                        /// SELF REMINDER: SWITCHED TO -> QUERY ON END, CHECK IF ENTRIES SIZE MATCHED
                        /// INSTEAD OF RELYING ON FETCH'S ROW INSERTED (IF REQUIRED)
                        if (row.intValue() != datas.size() || lines.size() != datas.size())
                            throw new CriticalFailureException("Multi row inserted size does not " +
                                    "matched original line datas' size. Row inserted: %s, original size: %s, mapped to lines size: %s"
                                            .formatted(row, datas.size(), lines.size()));

                        return row;
                    })
                    .doOnNext(a ->
                            log.info("Multi row transaction line inserted: {}", a))
                    .thenReturn(lines);

        });
    }
}
