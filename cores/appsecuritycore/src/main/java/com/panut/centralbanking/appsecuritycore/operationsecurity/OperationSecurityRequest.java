package com.panut.centralbanking.appsecuritycore.operationsecurity;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;


public class OperationSecurityRequest {
    private String operationKey;

    public OperationSecurityRequest(String operationKey) {
        this.operationKey = operationKey;
    }

    public OperationSecurityRequest() {
    }


    public String getOperationKey() {
        return operationKey;
    }

    public void setOperationKey(String operationKey) {
        this.operationKey = operationKey;
    }
}
