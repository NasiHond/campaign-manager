package com.fhict.campaignmanager.mapper;

import com.fhict.campaignmanager.domain.CampaignInvite;
import com.fhict.campaignmanager.dto.InviteResponse;
import org.springframework.stereotype.Service;

@Service
public class InviteMapper {
    private InviteMapper() {
        /* This utility class should not be instantiated */
    }

    public static InviteResponse toInviteResponse(CampaignInvite campaignInvite) {
        if (campaignInvite == null) {
            return null;
        }

        return InviteResponse.builder()
                .id(campaignInvite.getId())
                .campaign(CampaignMapper.toCampaignResponse(campaignInvite.getCampaign()))
                .invitedBy(UserMapper.toUserResponse(campaignInvite.getInvitedBy()))
                .invitedUser(UserMapper.toUserResponse(campaignInvite.getInvitedUser()))
                .role(campaignInvite.getRole())
                .inviteStatus(campaignInvite.getStatus())
                .expiresAt(campaignInvite.getExpiresAt())
                .build();
    }
}
