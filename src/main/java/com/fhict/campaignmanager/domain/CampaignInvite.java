package com.fhict.campaignmanager.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.Builder;
import lombok.EqualsAndHashCode;

import java.time.Instant;

@Getter
@Setter
@Builder(toBuilder = true)
@EqualsAndHashCode
public class CampaignInvite {
    private int id;
    private Campaign campaign;
    private User invitedBy;
    private User invitedUser;
    private Role role;
    private InviteStatus status;
    private Instant expiresAt;
}
