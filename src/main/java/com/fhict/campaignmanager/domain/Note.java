package com.fhict.campaignmanager.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@Builder(toBuilder = true)
public class Note {
    private String id;
    private StorageNode storageNode;
    private String content;
}
