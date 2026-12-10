package com.panut.centralbanking.transactionservice.core;

public enum FxDirection {
    BID,
    ASK,
    MID,
    TREASURY,
    MULTI,
    NONE;


    public boolean isAppliable() {
        return this != NONE;
    }

    public boolean MULTI() {
        return this == MULTI;
    }

    public boolean NONE() {
        return this == NONE;
    }
}
