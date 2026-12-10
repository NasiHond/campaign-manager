package com.fhict.campaignmanager.domain;


import lombok.Getter;
import lombok.Setter;
import lombok.Builder;

@Getter
@Setter
@Builder(toBuilder = true)
public class StorageNode {
    private int id;
    private Campaign campaign;
    private StorageNode parentNode;
    private String name;
    private String sortOrder;
    private boolean isFolder;
}
