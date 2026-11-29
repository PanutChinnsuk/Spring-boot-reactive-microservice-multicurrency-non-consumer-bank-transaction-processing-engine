package com.panut.centralbanking.securitygatewayservice.cleanup;

import com.panut.centralbanking.securitygatewayservice.testrepository.AccessSessionTestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class RepositoryCleanup {
    @Autowired
    private AccessSessionTestRepository testRepository;




    public void hardCleanUp(String... userIds) {
        Arrays.stream(userIds).forEach(id -> {
            testRepository.deleteByUserId(id).block();
        });
    }
}
