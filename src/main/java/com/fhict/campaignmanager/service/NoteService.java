package com.fhict.campaignmanager.service;

import com.fhict.campaignmanager.domain.Note;
import com.fhict.campaignmanager.domain.StorageNode;
import com.fhict.campaignmanager.exception.ResourceNotFoundException;
import com.fhict.campaignmanager.exception.UnauthorizedException;
import com.fhict.campaignmanager.repository.INoteRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class NoteService implements INoteService{
    private final INoteRepository noteRepository;
    private final IAuthService authService;

    public NoteService(INoteRepository noteRepository, IAuthService authService) {
        this.noteRepository = noteRepository;
        this.authService = authService;
    }

    public Note getNote(String id)
    {
        Note note = noteRepository.getNoteById(id).orElse(null);
        if (note == null)
        {
            throw new ResourceNotFoundException("Note with id " + id + " not found");
        }
        return note;
    }

    public Note getNoteFromStorageNode(int storageNodeId)
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authService.isAuthenticationValid(authentication)) {
            throw new UnauthorizedException("User is not authenticated or does not have the required permissions");
        }
        Note note = noteRepository.getNoteByStorageNodeId(storageNodeId).orElse(null);
        if (note == null) {
            throw new ResourceNotFoundException("Note with storage node id " + storageNodeId + " not found");
        }
        return note;
    }

    public Note createNote(StorageNode storageNode)
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authService.isAuthenticationValid(authentication)) {
            throw new UnauthorizedException("User is not authenticated or does not have the required permissions");
        }
        Note note = Note.builder().build();
        note.setStorageNode(storageNode);
        return noteRepository.save(note);
    }
}
