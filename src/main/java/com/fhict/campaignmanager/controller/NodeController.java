package com.fhict.campaignmanager.controller;

import com.fhict.campaignmanager.domain.StorageNode;
import com.fhict.campaignmanager.dto.StorageNodeResponse;
import com.fhict.campaignmanager.dto.CreateStorageNodeRequest;
import com.fhict.campaignmanager.dto.UpdateStorageNodeRequest;
import com.fhict.campaignmanager.mapper.NodeMapper;
import com.fhict.campaignmanager.service.INodeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/nodes")
public class NodeController {
    private final INodeService nodeService;

    public NodeController(INodeService nodeService) {
        this.nodeService = nodeService;
    }

    @GetMapping("/campaign/{id}")
    public List<StorageNodeResponse> getStorageNodesFromCampaign(@PathVariable int id)
    {
        List<StorageNode> storageNodes = nodeService.getStorageNodesForCampaign(id);
        return NodeMapper.toResponse(storageNodes);
    }

    @GetMapping("/{id}")
    public StorageNodeResponse getStorageNode(@PathVariable int id)
    {
        StorageNode storageNode = nodeService.getStorageNode(id);
        return NodeMapper.toResponse(storageNode);
    }

    @PostMapping()
    @ResponseStatus(HttpStatus.CREATED)
    public StorageNodeResponse createStorageNode(@RequestBody CreateStorageNodeRequest request)
    {
        StorageNode storageNode = nodeService.createStorageNode(request);
        return NodeMapper.toResponse(storageNode);
    }

    @PutMapping()
    public StorageNodeResponse updateStorageNode(@RequestBody UpdateStorageNodeRequest request)
    {
        StorageNode updatedStorageNode = nodeService.updateStorageNode(request);
        return NodeMapper.toResponse(updatedStorageNode);
    }

    @PutMapping("/sort-order")
    public StorageNodeResponse updateStorageNodeSortOrder(@RequestBody UpdateStorageNodeRequest request)
    {
        StorageNode updatedStorageNode = nodeService.changeSortOrder(request);
        return NodeMapper.toResponse(updatedStorageNode);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteStorageNode(@PathVariable int id)
    {
        nodeService.deleteStorageNode(id);
    }
}
