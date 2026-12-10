package com.fhict.campaignmanager.mapper;

import com.fhict.campaignmanager.domain.*;
import com.fhict.campaignmanager.persistence.entity.*;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

public class DomainEntityMapper {
    private DomainEntityMapper() {
        /* This utility class should not be instantiated */
    }

    public static User toDomain(UserEntity e) {
        return e == null ? null : User.builder().id(e.getId()).username(e.getUsername())
                .email(e.getEmail()).password(e.getPassword()).build();
    }
    public static UserEntity toEntity(User d) {
        return d == null ? null : UserEntity.builder().id(d.getId()).username(d.getUsername())
                .email(d.getEmail()).password(d.getPassword()).build();
    }
    public static Campaign toDomain(CampaignEntity e) {
        if (e == null) return null;
        var participants = new HashMap<User, Role>();
        e.getParticipantEntities().forEach(p -> participants.put(toDomain(p.getUser()), p.getRole()));
        return Campaign.builder().id(e.getId()).name(e.getName()).description(e.getDescription())
                .participants(participants).build();
    }
    public static CampaignEntity toEntity(Campaign d) {
        if (d == null) return null;
        CampaignEntity e = CampaignEntity.builder().id(d.getId()).name(d.getName())
                .description(d.getDescription()).build();
        if (d.getParticipants() != null) d.getParticipants().forEach((user, role) ->
                e.getParticipantEntities().add(new CampaignParticipantEntity(0, e, toEntity(user), role)));
        return e;
    }
    public static CampaignInvite toDomain(CampaignInvitationEntity e) {
        return e == null ? null : CampaignInvite.builder().id(e.getId())
                .campaign(toDomain(e.getCampaign())).invitedBy(toDomain(e.getInvitedBy()))
                .invitedUser(toDomain(e.getInvitedUser())).role(e.getRole()).status(e.getStatus())
                .expiresAt(e.getExpiresAt()).build();
    }
    public static CampaignInvitationEntity toEntity(CampaignInvite d) {
        return d == null ? null : CampaignInvitationEntity.builder().id(d.getId())
                .campaign(toEntity(d.getCampaign())).invitedBy(toEntity(d.getInvitedBy()))
                .invitedUser(toEntity(d.getInvitedUser())).role(d.getRole()).status(d.getStatus())
                .expiresAt(d.getExpiresAt()).build();
    }

    public static StorageNode toDomain(StorageNodeEntity e) {
        return e == null ? null : StorageNode.builder().id(e.getId()).campaign(toDomain(e.getCampaign()))
                .name(e.getName()).sortOrder(e.getSortOrder()).isFolder(e.isFolder())
                .parentNode(toDomain(e.getParentNode())).build();
    }

    public static StorageNodeEntity toEntity(StorageNode e) {
        Objects.requireNonNull(e, "StorageNode cannot be null");
        return toEntityNode(e);
    }

    private static StorageNodeEntity toEntityNode(StorageNode e) {
        if (e == null) return null;

        return StorageNodeEntity.builder()
                .id(e.getId())
                .campaign(toEntity(e.getCampaign()))
                .name(e.getName())
                .sortOrder(e.getSortOrder())
                .isFolder(e.isFolder())
                .parentNode(toEntityNode(e.getParentNode()))
                .build();
    }

    public static List<StorageNode> toDomainList(List<StorageNodeEntity> storageNodeEntities) {
        return storageNodeEntities.stream().map(DomainEntityMapper::toDomain).toList();
    }

    public static Note toDomain(NoteEntity noteEntity) {
        Objects.requireNonNull(noteEntity, "NoteEntity cannot be null");
        return Note.builder().id(noteEntity.getId()).storageNode(toDomain(noteEntity.getStorageNode()))
                .content(noteEntity.getContent()).build();
    }

    public static NoteEntity toEntity(Note note) {
        Objects.requireNonNull(note, "Note cannot be null");
        return NoteEntity.builder().id(note.getId()).storageNode(toEntity(note.getStorageNode()))
                .content(note.getContent()).build();
    }
}
