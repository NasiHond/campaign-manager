package com.fhict.campaignmanager.mapper;

import com.fhict.campaignmanager.domain.Note;
import com.fhict.campaignmanager.dto.NoteResponse;

public class NoteMapper {
    private NoteMapper() {
        /* This utility class should not be instantiated */
    }

    public static NoteResponse toResponse(Note note)
    {
        return NoteResponse.builder()
                .id(note.getId())
                .storageNode(NodeMapper.toResponse(note.getStorageNode()))
                .content(note.getContent())
                .build();
    }
}
