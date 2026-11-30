package com.fhict.campaignmanager.dto;

import lombok.*;
import jakarta.validation.constraints.NotBlank;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class LoginRequest {
    @NotBlank
    private String identifier;
    @NotBlank
    private String password;
}
