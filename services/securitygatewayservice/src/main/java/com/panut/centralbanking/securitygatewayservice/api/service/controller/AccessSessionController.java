package com.panut.centralbanking.securitygatewayservice.api.service.controller;

import com.panut.centralbanking.appcore.servicemaps.InternalServiceMapping;
import com.panut.centralbanking.appcore.servicemaps.map.SecurityGatewayService;
import com.panut.centralbanking.appsecuritycore.servicesecurity.aspect.annotations.ServiceHasAuthorityExpectsMono;
import com.panut.centralbanking.securitygatewayservice.api.service.request.CreateAccessRequest;
import com.panut.centralbanking.securitygatewayservice.api.service.response.CreateAccessResponse;
import com.panut.centralbanking.securitygatewayservice.application.access.service.AccessSessionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(InternalServiceMapping.API)
public class AccessSessionController {
    private final AccessSessionService accessSessionService;

    public AccessSessionController(AccessSessionService accessSessionService) {
        this.accessSessionService = accessSessionService;
    }



    @ServiceHasAuthorityExpectsMono(SecurityGatewayService.CREATE_ACCESS_METHOD)
    @PostMapping(SecurityGatewayService.CREATE_ACCESS_METHOD)
    public Mono<CreateAccessResponse> createAccess(@RequestBody
                                                   @Valid
                                                   CreateAccessRequest r) {
        return accessSessionService.createAccess(r);
    }
}
