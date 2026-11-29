package com.panut.centralbanking.securitygatewayservice.api.service.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class CreateAccessRequest {
    @NotBlank
    private String userId;

    @NotBlank
    private String username;

    @NotNull
    @NotEmpty
    private List<String> userRoles;

}
