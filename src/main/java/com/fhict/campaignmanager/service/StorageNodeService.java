package com.fhict.campaignmanager.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import com.fhict.campaignmanager.domain.Campaign;
import com.fhict.campaignmanager.domain.StorageNode;
import com.fhict.campaignmanager.domain.User;
import com.fhict.campaignmanager.dto.CreateStorageNodeRequest;
import com.fhict.campaignmanager.dto.UpdateStorageNodeRequest;
import com.fhict.campaignmanager.repository.IStorageNodeRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class StorageNodeService implements INodeService{
    private final IStorageNodeRepository storageNodeRepository;
    private final IAuthService authService;
    private final IUserService userService;
    private final ICampaignService campaignService;
    private final INoteService noteService;

    public StorageNodeService(IStorageNodeRepository storageNodeRepository,
                              IAuthService authService,
                              IUserService userService,
                              ICampaignService campaignService, INoteService noteService) {
        this.storageNodeRepository = storageNodeRepository;
        this.authService = authService;
        this.userService = userService;
        this.campaignService = campaignService;
        this.noteService = noteService;
    }

    public List<StorageNode> getStorageNodesForCampaign(int i) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authService.isAuthenticationValid(authentication)) {
            return List.of();
        }
        User user = userService.getUserByUsername(authentication.getName());
        Campaign campaign = campaignService.getCampaign(i);
        //check if user is participant of campaign
        if (campaign.getParticipants().keySet().stream().noneMatch(participant -> participant.getId() == user.getId())) {
            return List.of();
        }
        return storageNodeRepository.findAllByCampaignId(i).stream().toList();
    }

    public StorageNode getStorageNode(int id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authService.isAuthenticationValid(authentication)) {
            return null;
        }
        User user = userService.getUserByUsername(authentication.getName());
        StorageNode storageNode = storageNodeRepository.findById(id).orElse(null);
        if (storageNode == null) {
            return null;
        }
        Campaign campaign = storageNode.getCampaign();
        //check if user is participant of campaign
        if (campaign.getParticipants().keySet().stream().noneMatch(participant -> participant.getId() == user.getId())) {
            return null;
        }
        return storageNode;
    }

    public StorageNode createStorageNode(CreateStorageNodeRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authService.isAuthenticationValid(authentication)) {
            return null;
        }
        User user = userService.getUserByUsername(authentication.getName());
        Campaign campaign = campaignService.getCampaign(request.getCampaignId());
        //check if user is participant of campaign
        if (campaign.getParticipants().keySet().stream().noneMatch(participant -> participant.getId() == user.getId())) {
            return null;
        }

        StorageNode storageNode = StorageNode.builder()
                .campaign(campaign)
                .name(request.getName())
                .isFolder(request.isFolder())
                .build();
        storageNode.setCampaign(campaign);
        storageNode.setName(request.getName());
        storageNode.setFolder(request.isFolder());

        StorageNode parentNode = null;
        if (request.getParentNodeId() != null) {
            parentNode = storageNodeRepository.findById(request.getParentNodeId()).orElse(null);
            if (parentNode == null
                    || !parentNode.isFolder()
                    || parentNode.getCampaign() == null
                    || parentNode.getCampaign().getId() != request.getCampaignId()) {
                return null;
            }
        }

        List<StorageNode> siblings = parentNode == null
                ? storageNodeRepository.findByParentNodeIsNull().stream()
                    .filter(node -> node.getCampaign() != null
                            && node.getCampaign().getId() == campaign.getId())
                    .toList()
                : storageNodeRepository.findByParentNodeId(parentNode.getId());
        siblings = new ArrayList<>(siblings);
        siblings.sort(Comparator.comparingDouble(node -> Double.parseDouble(node.getSortOrder())));
        if (!setSortOrder(storageNode, siblings, request.getSortOrder())) {
            return null;
        }
        storageNode.setParentNode(parentNode);

        StorageNode savedNode = storageNodeRepository.save(storageNode);
        if (!request.isFolder()) {
            noteService.createNote(savedNode);
        }
        return savedNode;
    }

    public StorageNode changeSortOrder(UpdateStorageNodeRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authService.isAuthenticationValid(authentication)) {
            return null;
        }
        User user = userService.getUserByUsername(authentication.getName());
        StorageNode storageNode = storageNodeRepository.findById(request.getId()).orElse(null);
        if (storageNode == null) {
            return null;
        }
        Campaign campaign = storageNode.getCampaign();
        //check if user is participant of campaign
        if (campaign.getParticipants().keySet().stream().noneMatch(participant -> participant.getId() == user.getId())) {
            return null;
        }

        StorageNode newParentNode = null;
        if (request.getParentNodeId() != null) {
            newParentNode = storageNodeRepository.findById(request.getParentNodeId()).orElse(null);
            if (!isValidParentNode(newParentNode, storageNode)) {
                return null;
            }
        }

        List<StorageNode> children = new ArrayList<>(newParentNode == null
                ? storageNodeRepository.findByParentNodeIsNull().stream()
                    .filter(child -> child.getCampaign() != null
                            && child.getCampaign().getId() == storageNode.getCampaign().getId())
                    .toList()
                : storageNodeRepository.findByParentNodeId(newParentNode.getId()));
        children.sort(Comparator.comparingDouble(child -> Double.parseDouble(child.getSortOrder())));

        children.removeIf(child -> child.getId() == storageNode.getId());
        if (!setSortOrder(storageNode, children, request.getSortOrder())) {
            return null;
        }
        storageNode.setParentNode(newParentNode);
        return storageNodeRepository.save(storageNode);
    }

    private boolean isValidParentNode(StorageNode parentNode, StorageNode storageNode) {
        if (parentNode == null
                || !parentNode.isFolder()
                || parentNode.getCampaign() == null
                || parentNode.getCampaign().getId() != storageNode.getCampaign().getId()) {
            return false;
        }

        StorageNode ancestor = parentNode;
        while (ancestor != null) {
            if (ancestor.getId() == storageNode.getId()) {
                return false;
            }
            ancestor = ancestor.getParentNode();
        }
        return true;
    }

    private boolean setSortOrder(StorageNode storageNode, List<StorageNode> children,
                                 Integer targetIndex) {
        //if no siblings, set sort order to 0.1 and return true if targetIndex is null or 0
        if (children == null || children.isEmpty()) {
            storageNode.setSortOrder("0.1");
            return targetIndex == null || targetIndex == 0;
        }
        //if targetIndex is null, set it to the end of the list
        if (targetIndex == null) {
            targetIndex = children.size();
        }
        //check if targetIndex is within bounds
        if (targetIndex < 0 || targetIndex > children.size()) {
            return false;
        }
        if (targetIndex == 0) {
            double firstChildSortOrder = Double.parseDouble(children.getFirst().getSortOrder());
            storageNode.setSortOrder(formatSortOrder(firstChildSortOrder / 2));
            return true;
        }
        if (targetIndex == children.size()) {
            double lastChildSortOrder = Double.parseDouble(children.get(targetIndex - 1).getSortOrder());
            if (lastChildSortOrder >= 0.9) {
                storageNode.setSortOrder(formatSortOrder((lastChildSortOrder + 1) / 2));
            } else {
                storageNode.setSortOrder(formatSortOrder(lastChildSortOrder + 0.1));
            }
            return true;
        }

        //calculate average of sort order of the two children at targetIndex - 1 and targetIndex
        String sortOrderBefore = children.get(targetIndex - 1).getSortOrder();
        String sortOrderAfter = children.get(targetIndex).getSortOrder();
        double average = (Double.parseDouble(sortOrderBefore)
                + Double.parseDouble(sortOrderAfter)) / 2;
        storageNode.setSortOrder(formatSortOrder(average));
        if (storageNode.getSortOrder().equals(sortOrderBefore)
                || storageNode.getSortOrder().equals(sortOrderAfter)) {
            storageNode.setSortOrder(formatSortOrder(average + 0.5));
        }
        return true;
    }

    private String formatSortOrder(double sortOrder) {
        return BigDecimal.valueOf(sortOrder)
                .setScale(10, RoundingMode.HALF_UP)
                .stripTrailingZeros()
                .toPlainString();
    }

    public StorageNode updateStorageNode(UpdateStorageNodeRequest request)
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authService.isAuthenticationValid(authentication)) {
            return null;
        }
        User user = userService.getUserByUsername(authentication.getName());
        StorageNode storageNode = storageNodeRepository.findById(request.getId()).orElse(null);
        if (storageNode == null) {
            return null;
        }
        Campaign campaign = storageNode.getCampaign();
        //check if user is participant of campaign
        if (campaign.getParticipants().keySet().stream().noneMatch(participant -> participant.getId() == user.getId())) {
            return null;
        }
        storageNode.setName(request.getName());
        return storageNodeRepository.save(storageNode);
    }

    public boolean deleteStorageNode(int id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authService.isAuthenticationValid(authentication)) {
            return false;
        }
        User user = userService.getUserByUsername(authentication.getName());
        StorageNode storageNode = storageNodeRepository.findById(id).orElse(null);
        if (storageNode == null) {
            return false;
        }
        Campaign campaign = storageNode.getCampaign();
        //check if user is participant of campaign
        if (campaign.getParticipants().keySet().stream().noneMatch(participant -> participant.getId() == user.getId())) {
            return false;
        }
        deleteChildren(storageNode);
        storageNodeRepository.delete(storageNode);
        return true;
    }

    private void deleteChildren(StorageNode parent) {
        List<StorageNode> children = storageNodeRepository.findByParentNodeId(parent.getId());
        for (StorageNode child : children) {
            deleteChildren(child);
            storageNodeRepository.delete(child);
        }
    }
}
