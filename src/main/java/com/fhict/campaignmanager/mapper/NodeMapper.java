package com.fhict.campaignmanager.mapper;

import com.fhict.campaignmanager.domain.StorageNode;
import com.fhict.campaignmanager.dto.StorageNodeResponse;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class NodeMapper {
    private NodeMapper() {
        /* This utility class should not be instantiated */
    }


    public static StorageNodeResponse toResponse(StorageNode storageNode) {
        if (storageNode == null) {
            return null;
        }

        return StorageNodeResponse.builder()
                .id(storageNode.getId())
                .name(storageNode.getName())
                .parentNode(toResponse(storageNode.getParentNode()))
                .campaign(CampaignMapper.toCampaignResponse(storageNode.getCampaign()))
                .sortOrder(storageNode.getSortOrder())
                .isFolder(storageNode.isFolder())
                .build();
    }

    public static List<StorageNodeResponse> toResponse(List<StorageNode> storageNodes) {
        if (storageNodes == null || storageNodes.isEmpty()) {
            return Collections.emptyList();
        }

        return storageNodes.stream()
                .map(NodeMapper::toResponse)
                .toList();
    }
}
