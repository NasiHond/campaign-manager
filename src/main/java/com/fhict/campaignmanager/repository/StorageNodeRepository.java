package com.fhict.campaignmanager.repository;

import com.fhict.campaignmanager.domain.StorageNode;
import com.fhict.campaignmanager.mapper.DomainEntityMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class StorageNodeRepository implements IStorageNodeRepository{
    private final JPAStorageNodeRepository jpaStorageNodeRepository;

    public StorageNodeRepository(JPAStorageNodeRepository jpaStorageNodeRepository) {
        this.jpaStorageNodeRepository = jpaStorageNodeRepository;
    }

    public List<StorageNode> findAllByCampaignId(int campaignId) {
        return DomainEntityMapper.toDomainList(jpaStorageNodeRepository.findAllByCampaignId(campaignId));
    }

    public List<StorageNode> findByParentNodeId(int parentNodeId) {
        return DomainEntityMapper.toDomainList(jpaStorageNodeRepository.findByParentNode_Id(parentNodeId));
    }

    public List<StorageNode> findByParentNodeIsNull() {
        return DomainEntityMapper.toDomainList(jpaStorageNodeRepository.findByParentNodeIsNull());
    }

    public StorageNode save(StorageNode storageNode) {
        return DomainEntityMapper.toDomain(jpaStorageNodeRepository.save(DomainEntityMapper.toEntity(storageNode)));
    }

    public Optional<StorageNode> findById(int storageNodeId) {
        return Optional.ofNullable(DomainEntityMapper.toDomain(jpaStorageNodeRepository.findById(storageNodeId).orElse(null)));
    }

    public void delete(StorageNode storageNode) {
        jpaStorageNodeRepository.delete(DomainEntityMapper.toEntity(storageNode));
    }
}
