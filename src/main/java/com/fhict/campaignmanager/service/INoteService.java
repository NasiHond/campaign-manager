package com.fhict.campaignmanager.service;

import com.fhict.campaignmanager.domain.Note;
import com.fhict.campaignmanager.domain.StorageNode;

public interface INoteService {
    Note getNote(String id);

    Note getNoteFromStorageNode(int storageNodeId);

    Note createNote(StorageNode storageNode);
}
