package com.panut.centralbanking.appsecuritycore.operationsecurity.aspect.annotations.parameteridentity;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.PARAMETER)
public @interface OperationKeyRequest {
}
