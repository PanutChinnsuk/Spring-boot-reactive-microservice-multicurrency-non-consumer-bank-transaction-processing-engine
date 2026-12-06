package com.panut.centralbanking.appcore.integrationtest;

public class SeededDatabase {
    public static final int DATABASE_DECIMAL_DIGITS = 4;

    public static final String ID_USER_1 = "TEST";

    public static final String ID_ACCOUNT_BALANCE_CHANGE_EVENT_PLACEHOLDER = "TEST";

    public static final String ID_INVALID_1 = "T1";
    public static final String ID_INVALID_2 = "T2";

    public static final String ID_FX_RATE_USD_THB = "TEST";
    public static final String ID_FX_RATE_USD_CAD = "TEST2";
    public static final String ID_FX_RATE_USD_AED = "TEST3";

    public static final String ID_CUSTOMER_1 = "TEST";
    public static final String ID_NORMAL_ACCOUNT_1 = "TEST";
    public static final String ID_NORMAL_ACCOUNT_2 = "TEST2";
    public static final String ID_EMPTY_ACCOUNT_1 = "TEST_EMPTY";
    public static final String ID_EMPTY_ACCOUNT_2 = "TEST_EMPTY2";
    public static final String ID_EMPTY_ACCOUNT_3 = "TEST_EMPTY3";
    public static final String ID_EMPTY_ACCOUNT_4 = "TEST_EMPTY4";
    public static final String ID_EMPTY_ACCOUNT_5 = "TEST_EMPTY5";
    public static final String ID_EMPTY_ACCOUNT_6 = "TEST_EMPTY6";

    public static final String ID_INTERNAL_ACCOUNT_1 = "INTERNAL";
    public static final String ID_INTERNAL_ACCOUNT_2 = "INTERNAL2";
    public static final String ID_TRANSACTION_NO_ASSET_EXPENSE = "TEST_NO_ASSET_EXPENSE";
    public static final String ID_TRANSACTION_ASSET_EXPENSE = "TEST_ASSET_EXPENSE";
    public static final String ID_TRANSACTION_OVERDRAFT = "TEST_OVERDRAFTED";

    public static final String ID_TRANSACTION_AUTHORIZED_NO_ASSET_EXPENSE =
            "TEST_AUTHORIZED_NO_ASSET_EXPENSE";
    public static final String ID_TRANSACTION_AUTHORIZED_ASSET_EXPENSE =
            "TEST_AUTHORIZED_ASSET_EXPENSE";
    public static final String ID_TRANSACTION_AUTHORIZED_OVERDRAFT =
            "TEST_AUTHORIZED_OVERDRAFTED";

    public static final String ID_PENDING_TRANSACTION_1 = "TEST";
    public static final String ID_PENDING_TRANSACTION_2 = "TEST2";
    public static final String ID_EMPTY_PENDING_AUTHORIZE_TRANSACTION_1 = "TEST_EMPTY_PENDING_AUTHORIZED";
    public static final String ID_EMPTY_PENDING_POSTED_TRANSACTION_1 = "TEST_EMPTY_PENDING_POSTED";

    public static final String ID_ACCOUNT_OVERDRAFT_RECORD_WITH_NO_TRANSACTION_1 = "TEST";
    public static final String ID_ACCOUNT_OVERDRAFT_RECORD_WITH_NO_TRANSACTION_2 = "TEST2";


    public static final String ID_PENDING_ACCOUNT_BALANCE_CHANGE_EVENT_1 = "TEST1";
    public static final String ID_PENDING_ACCOUNT_BALANCE_CHANGE_EVENT_2 = "TEST2";
    public static final String ID_PENDING_ACCOUNT_BALANCE_CHANGE_EVENT_3 = "TEST3";
    public static final String ID_PENDING_ACCOUNT_BALANCE_CHANGE_EVENT_4 = "TEST4";

    public static final String ID_EMPTY_OVERDRAFT_PAYMENT_TYPE_TRANSACTION_1 = "TEST_EMPTY_OVERDRAFT";
    public static final String ID_EMPTY_ACCOUNT_OVERDRAFT_1 = "TEST_EMPTY";
    public static final String ID_EMPTY_ACCOUNT_OVERDRAFT_2 = "TEST_EMPTY2";

    public static final String ID_REVERSED_TRANSACTION_UNSETTLED_CHILD = "TEST_REVERSED_OF_TEST_EMPTY";

    public static final String ID_SETTLED_TRANSACTION = "TEST_SETTLED";
    public static final String ID_SETTLED_TRANSACTION_WITH_FX_RATE_ID = "TEST_SETTLED_WITH_FX_RATE_ID";

    public static final String ID_TRANSACTION_FOR_CANCEL_NO_PROC_EVENTS =
            "TEST_CANCEL_NO_PROCESSED_EVENT";
    public static final String ID_TRANSACTION_FOR_CANCEL_PROC_EVENTS =
            "TEST_CANCEL_PROCESSED_EVENT";
    public static final String ID_TRANSACTION_FOR_CANCEL_PROC_EVENTS_WITH_OVERDRAFT_CONTENTS =
            "TEST_CANCEL_PROCESSED_WITH_OVERDRAFT_CONTENT";
    public static final String ID_TRANSACTION_FOR_CANCEL_HAS_EVERYTHING =
            "TEST_CANCEL_HAS_EVERYTHING";


    public static final String ID_LEDGER_ACCOUNT_NO_ASSET_EXPENSE = "TEST_NO_ASSET_EXPENSE";
    public static final String ID_LEDGER_ACCOUNT_ASSET = "TEST_ASSET";
    public static final String ID_LEDGER_ACCOUNT_EXPENSE = "TEST_EXPENSE";

    public static final String ID_TRANSACTION_LINE_1 = "TEST";
}
