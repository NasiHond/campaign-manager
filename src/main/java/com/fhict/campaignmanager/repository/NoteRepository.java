package com.fhict.campaignmanager.repository;

import com.fhict.campaignmanager.domain.Note;
import com.fhict.campaignmanager.mapper.DomainEntityMapper;
import com.fhict.campaignmanager.persistence.entity.NoteEntity;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class NoteRepository implements INoteRepository{
    private final JPANoteRepository jpaNoteRepository;

    public NoteRepository(JPANoteRepository jpaNoteRepository) {
        this.jpaNoteRepository = jpaNoteRepository;
    }

    public Optional<Note> getNoteById(String id) {
        return Optional.ofNullable(DomainEntityMapper.toDomain(jpaNoteRepository.findById(id).orElse(null)));
    }

    public Optional<Note> getNoteByStorageNodeId(int storageNodeId)
    {
        return Optional.ofNullable(DomainEntityMapper.toDomain(jpaNoteRepository.findByStorageNode_Id(storageNodeId).orElse(null)));
    }

    public Note save(Note note) {
        NoteEntity noteEntity = DomainEntityMapper.toEntity(note);
        NoteEntity savedNoteEntity = jpaNoteRepository.save(noteEntity);
        return DomainEntityMapper.toDomain(savedNoteEntity);
    }
}
