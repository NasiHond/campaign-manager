package com.fhict.campaignmanager.repository;

import com.fhict.campaignmanager.domain.Note;

import java.util.Optional;

public interface INoteRepository {
    Optional<Note>getNoteById(String id);
    Optional<Note>getNoteByStorageNodeId(int storageNodeId);
    Note save(Note note);
}
