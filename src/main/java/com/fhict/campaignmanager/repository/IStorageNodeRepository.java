package com.fhict.campaignmanager.repository;

import com.fhict.campaignmanager.domain.StorageNode;

import java.util.List;
import java.util.Optional;

public interface IStorageNodeRepository {
    List<StorageNode> findAllByCampaignId(int campaignId);
    List<StorageNode> findByParentNodeId(int parentNodeId);
    List<StorageNode> findByParentNodeIsNull();
    StorageNode save(StorageNode storageNode);
    Optional<StorageNode> findById(int storageNodeId);
    void delete(StorageNode storageNode);
}
