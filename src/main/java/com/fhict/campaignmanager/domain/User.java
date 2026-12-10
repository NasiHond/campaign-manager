package com.fhict.campaignmanager.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.Builder;
import lombok.EqualsAndHashCode;

@Getter
@Setter
@Builder(toBuilder = true)
@EqualsAndHashCode
public class User {
    private int id;
    private String username;
    private String email;
    private String password;
}
