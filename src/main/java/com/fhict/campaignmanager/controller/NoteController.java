package com.fhict.campaignmanager.controller;

import com.fhict.campaignmanager.dto.CreateNoteRequest;
import com.fhict.campaignmanager.dto.NoteResponse;
import com.fhict.campaignmanager.mapper.NoteMapper;
import com.fhict.campaignmanager.service.INodeService;
import com.fhict.campaignmanager.service.NoteService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notes")
public class NoteController {
    private final NoteService noteService;
    private final INodeService nodeService;

    public NoteController(NoteService noteService, INodeService nodeService) {
        this.noteService = noteService;
        this.nodeService = nodeService;
    }

    @GetMapping("/{storageNodeId}")
    public NoteResponse getNoteByStorageNodeId(@PathVariable String storageNodeId) {
        return NoteMapper.toResponse(noteService.getNoteFromStorageNode(Integer.parseInt(storageNodeId)));
    }

    @GetMapping("/note/{id}")
    public NoteResponse getNoteById(@PathVariable String id) {
        return NoteMapper.toResponse(noteService.getNote(id));
    }

    @PostMapping()
    @ResponseStatus(HttpStatus.CREATED)
    public NoteResponse createNote(@RequestBody CreateNoteRequest request) {
        return NoteMapper.toResponse(noteService.createNote(
                nodeService.getStorageNode(request.getStorageNodeId())));
    }
}
