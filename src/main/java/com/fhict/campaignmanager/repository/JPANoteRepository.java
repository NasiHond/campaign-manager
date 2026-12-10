package com.fhict.campaignmanager.repository;

import com.fhict.campaignmanager.persistence.entity.NoteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JPANoteRepository extends JpaRepository<NoteEntity, Integer> {
    Optional<NoteEntity> findById(String id);

    Optional<NoteEntity> findByStorageNode_Id(int storageNodeId);
}
