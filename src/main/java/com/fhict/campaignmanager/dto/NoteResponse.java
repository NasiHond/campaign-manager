package com.fhict.campaignmanager.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Builder(toBuilder = true)
public class NoteResponse {
    private String id;
    private StorageNodeResponse storageNode;
    private String content;
}
