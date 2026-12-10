package com.fhict.campaignmanager.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import java.util.Map;
import java.util.HashMap;

@Getter
@Setter
@Builder(toBuilder = true)
@EqualsAndHashCode
public class Campaign {
    private int id;
    private String name;
    private String description;
    @Builder.Default
    private Map<User, Role> participants = new HashMap<>();
}
