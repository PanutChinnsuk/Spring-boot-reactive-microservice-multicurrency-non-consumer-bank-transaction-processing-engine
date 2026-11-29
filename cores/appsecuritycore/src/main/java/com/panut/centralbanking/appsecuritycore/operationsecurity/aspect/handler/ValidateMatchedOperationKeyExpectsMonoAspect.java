package com.panut.centralbanking.appsecuritycore.operationsecurity.aspect.handler;


import com.panut.centralbanking.appcore.exceptions.SystemMisused;
import com.panut.centralbanking.appcore.exceptions.Unauthorized;
import com.panut.centralbanking.appsecuritycore.operationsecurity.OperationSecurityRequest;
import com.panut.centralbanking.appsecuritycore.operationsecurity.aspect.annotations.ValidateMatchedOperationKeyExpectsMono;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;




@Aspect
public class ValidateMatchedOperationKeyExpectsMonoAspect {


    @Around("@annotation(anno)")
    public Object validateMatched(ProceedingJoinPoint jp,
                                  ValidateMatchedOperationKeyExpectsMono anno) {
        return Mono.defer(() -> {
            var args = jp.getArgs();


            var errorPrefix = "ValidateMatchedOperationKeyExpectsMono required current" +
                    " method ";

            if (args.length <= 0)
                throw new SystemMisused(
                        errorPrefix + "to have atleast one arg"
                );


            if (args[0] instanceof OperationSecurityRequest r) {
                String fromRequest = r.getOperationKey();

                if (fromRequest == null)
                    throw new IllegalStateException("Current method has" +
                            " OperationSecurityRequest but key value is null.");
                if (fromRequest.isBlank())
                    throw new IllegalStateException("Current method has" +
                            " OperationSecurityRequest but key value is blank.");

                String operationKey = anno.operationKey();
                if (!operationKey.equals(fromRequest))
                    throw new Unauthorized("Mismatched operation key.");
            }else {
                throw new SystemMisused(
                       errorPrefix + "to have first parameter as class: " +
                               OperationSecurityRequest.class.getCanonicalName()
                );
            }

            try {
                return (Mono<?>) jp.proceed();
            } catch (Throwable e) {
                throw new RuntimeException(e);
            }
        });
    }

}
