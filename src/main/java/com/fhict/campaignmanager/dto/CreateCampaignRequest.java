package com.fhict.campaignmanager.dto;

import lombok.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class CreateCampaignRequest
{
    @NotBlank
    @Size(max = 255)
    private String name;
    @NotBlank
    private String description;
}
