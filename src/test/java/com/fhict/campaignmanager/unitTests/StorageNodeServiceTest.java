package com.fhict.campaignmanager.unitTests;

import com.fhict.campaignmanager.domain.Campaign;
import com.fhict.campaignmanager.domain.Role;
import com.fhict.campaignmanager.domain.StorageNode;
import com.fhict.campaignmanager.domain.User;
import com.fhict.campaignmanager.dto.CreateStorageNodeRequest;
import com.fhict.campaignmanager.dto.UpdateStorageNodeRequest;
import com.fhict.campaignmanager.repository.IStorageNodeRepository;
import com.fhict.campaignmanager.service.ICampaignService;
import com.fhict.campaignmanager.service.IAuthService;
import com.fhict.campaignmanager.service.INoteService;
import com.fhict.campaignmanager.service.IUserService;
import com.fhict.campaignmanager.service.StorageNodeService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StorageNodeServiceTest {
    @Mock private IStorageNodeRepository storageNodeRepository;
    @Mock private IAuthService authService;
    @Mock private IUserService userService;
    @Mock private ICampaignService campaignService;
    @Mock private INoteService noteService;

    private StorageNodeService storageNodeService;

    @BeforeEach
    void setUp() {
        storageNodeService = new StorageNodeService(
                storageNodeRepository, authService, userService, campaignService, noteService);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getStorageNodesForCampaign_returnsNodesForParticipant() {
        User user = authenticateAsParticipant("testuser");
        Campaign campaign = campaignWith(user);
        StorageNode node = node(100, campaign, null, "file", false, "0.1");
        when(campaignService.getCampaign(10)).thenReturn(campaign);
        when(storageNodeRepository.findAllByCampaignId(10)).thenReturn(List.of(node));

        assertEquals(List.of(node), storageNodeService.getStorageNodesForCampaign(10));
        verify(storageNodeRepository).findAllByCampaignId(10);
    }

    @Test
    void getStorageNodesForCampaign_returnsEmptyForNonParticipantOrUnauthenticatedUser() {
        authenticateAsParticipant("testuser");
        when(campaignService.getCampaign(10)).thenReturn(Campaign.builder()
                .id(10).participants(Map.of()).build());

        assertTrue(storageNodeService.getStorageNodesForCampaign(10).isEmpty());
        verify(storageNodeRepository, never()).findAllByCampaignId(anyInt());

        SecurityContextHolder.clearContext();
        assertTrue(storageNodeService.getStorageNodesForCampaign(10).isEmpty());
        verifyNoMoreInteractions(storageNodeRepository);
    }

    @Test
    void getStorageNodesForCampaign_returnsEmptyForInvalidAuthentication() {
        authenticate("testuser");
        when(authService.isAuthenticationValid(any())).thenReturn(false);

        assertTrue(storageNodeService.getStorageNodesForCampaign(10).isEmpty());
        verifyNoInteractions(userService, campaignService, storageNodeRepository);
    }

    @Test
    void getStorageNode_returnsNodeForCampaignParticipant() {
        User user = authenticateAsParticipant("testuser");
        Campaign campaign = campaignWith(user);
        StorageNode node = node(100, campaign, null, "file", false, "0.1");
        when(storageNodeRepository.findById(100)).thenReturn(Optional.of(node));

        assertSame(node, storageNodeService.getStorageNode(100));
    }

    @Test
    void getStorageNode_returnsNullForMissingOrUnauthorizedNode() {
        authenticateAsParticipant("testuser");
        when(storageNodeRepository.findById(100)).thenReturn(Optional.empty());
        assertNull(storageNodeService.getStorageNode(100));

        StorageNode node = node(100, Campaign.builder().id(10).participants(Map.of()).build(),
                null, "file", false, "0.1");
        when(storageNodeRepository.findById(101)).thenReturn(Optional.of(node));
        assertNull(storageNodeService.getStorageNode(101));
    }

    @Test
    void createStorageNode_createsFileAndAssociatedNote() {
        User user = authenticateAsParticipant("testuser");
        Campaign campaign = campaignWith(user);
        when(campaignService.getCampaign(10)).thenReturn(campaign);
        when(storageNodeRepository.findByParentNodeIsNull()).thenReturn(List.of());
        when(storageNodeRepository.save(any(StorageNode.class))).thenAnswer(invocation -> {
            StorageNode saved = invocation.getArgument(0);
            saved.setId(200);
            return saved;
        });

        StorageNode result = storageNodeService.createStorageNode(createRequest(null, false, null));

        assertEquals(200, result.getId());
        assertEquals(campaign, result.getCampaign());
        assertEquals("file", result.getName());
        assertEquals("0.1", result.getSortOrder());
        verify(noteService).createNote(result);
    }

    @Test
    void createStorageNode_folderDoesNotCreateNote() {
        User user = authenticateAsParticipant("testuser");
        when(campaignService.getCampaign(10)).thenReturn(campaignWith(user));
        when(storageNodeRepository.findByParentNodeIsNull()).thenReturn(List.of());
        when(storageNodeRepository.save(any(StorageNode.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StorageNode result = storageNodeService.createStorageNode(createRequest(null, true, null));

        assertTrue(result.isFolder());
        assertEquals("0.1", result.getSortOrder());
        verifyNoInteractions(noteService);
    }

    @Test
    void createStorageNode_appendsRootNodeWhenSortIndexIsNull() {
        User user = authenticateAsParticipant("testuser");
        Campaign campaign = campaignWith(user);
        StorageNode existing = node(1, campaign, null, "existing", true, "0.2");
        when(campaignService.getCampaign(10)).thenReturn(campaign);
        when(storageNodeRepository.findByParentNodeIsNull()).thenReturn(List.of(existing));
        when(storageNodeRepository.save(any(StorageNode.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StorageNode created = storageNodeService.createStorageNode(createRequest(null, true, null));

        assertEquals("0.3", created.getSortOrder());
        assertNull(created.getParentNode());
    }

    @Test
    void createStorageNode_placesChildAtRequestedSortIndex() {
        User user = authenticateAsParticipant("testuser");
        Campaign campaign = campaignWith(user);
        StorageNode parent = node(20, campaign, null, "folder", true, null);
        StorageNode first = node(21, campaign, parent, "first", false, "0.1");
        StorageNode second = node(22, campaign, parent, "second", false, "0.2");
        when(campaignService.getCampaign(10)).thenReturn(campaign);
        when(storageNodeRepository.findById(20)).thenReturn(Optional.of(parent));
        when(storageNodeRepository.findByParentNodeId(20)).thenReturn(List.of(first, second));
        when(storageNodeRepository.save(any(StorageNode.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StorageNode created = storageNodeService.createStorageNode(createRequest(20, false, 1));

        assertEquals("0.15", created.getSortOrder());
        assertSame(parent, created.getParentNode());
    }

    @Test
    void createStorageNode_appendsAfterExistingChildren() {
        User user = authenticateAsParticipant("testuser");
        Campaign campaign = campaignWith(user);
        StorageNode parent = node(20, campaign, null, "folder", true, null);
        when(campaignService.getCampaign(10)).thenReturn(campaign);
        when(storageNodeRepository.findById(20)).thenReturn(Optional.of(parent));
        when(storageNodeRepository.findByParentNodeId(20))
                .thenReturn(List.of(node(21, campaign, parent, "child", false, "0.9")));
        when(storageNodeRepository.save(any(StorageNode.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StorageNode created = storageNodeService.createStorageNode(createRequest(20, true, null));

        assertEquals("0.95", created.getSortOrder());
    }

    @Test
    void createStorageNode_rejectsInvalidParentAndSortIndex() {
        User user = authenticateAsParticipant("testuser");
        Campaign campaign = campaignWith(user);
        when(campaignService.getCampaign(10)).thenReturn(campaign);
        when(storageNodeRepository.findById(20)).thenReturn(Optional.empty());
        assertNull(storageNodeService.createStorageNode(createRequest(20, true, null)));

        StorageNode fileParent = node(21, campaign, null, "file", false, null);
        when(storageNodeRepository.findById(21)).thenReturn(Optional.of(fileParent));
        assertNull(storageNodeService.createStorageNode(createRequest(21, true, null)));

        StorageNode folder = node(22, campaign, null, "folder", true, null);
        when(storageNodeRepository.findById(22)).thenReturn(Optional.of(folder));
        when(storageNodeRepository.findByParentNodeId(22)).thenReturn(List.of());
        assertNull(storageNodeService.createStorageNode(createRequest(22, true, 1)));
        verify(storageNodeRepository, never()).save(any(StorageNode.class));
    }

    @Test
    void createStorageNode_rejectsNonParticipantAndInvalidAuthentication() {
        authenticate("testuser");
        when(authService.isAuthenticationValid(any())).thenReturn(true);
        when(userService.getUserByUsername("testuser")).thenReturn(User.builder().id(1).build());
        when(campaignService.getCampaign(10)).thenReturn(
                Campaign.builder().id(10).participants(Map.of()).build());

        assertNull(storageNodeService.createStorageNode(createRequest(null, false, null)));
        verify(storageNodeRepository, never()).save(any(StorageNode.class));

        SecurityContextHolder.clearContext();
        assertNull(storageNodeService.createStorageNode(createRequest(null, false, null)));
    }

    @Test
    void changeSortOrder_movesNodeToRequestedIndex() {
        User user = authenticateAsParticipant("testuser");
        Campaign campaign = campaignWith(user);
        StorageNode first = node(1, campaign, null, "first", false, "0.1");
        StorageNode moving = node(2, campaign, null, "moving", false, "0.2");
        StorageNode last = node(3, campaign, null, "last", false, "0.3");
        when(storageNodeRepository.findById(2)).thenReturn(Optional.of(moving));
        when(storageNodeRepository.findByParentNodeIsNull()).thenReturn(List.of(first, moving, last));
        when(storageNodeRepository.save(any(StorageNode.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StorageNode result = storageNodeService.changeSortOrder(updateRequest(2, null, 0));

        assertSame(moving, result);
        assertEquals("0.05", moving.getSortOrder());
    }

    @Test
    void changeSortOrder_movesNodeIntoValidFolder() {
        User user = authenticateAsParticipant("testuser");
        Campaign campaign = campaignWith(user);
        StorageNode folder = node(20, campaign, null, "folder", true, null);
        StorageNode moving = node(21, campaign, null, "moving", false, "0.2");
        StorageNode sibling = node(22, campaign, folder, "sibling", false, "0.1");
        when(storageNodeRepository.findById(21)).thenReturn(Optional.of(moving));
        when(storageNodeRepository.findById(20)).thenReturn(Optional.of(folder));
        when(storageNodeRepository.findByParentNodeId(20)).thenReturn(List.of(sibling));
        when(storageNodeRepository.save(any(StorageNode.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StorageNode result = storageNodeService.changeSortOrder(updateRequest(21, 20, 0));

        assertSame(folder, result.getParentNode());
        assertEquals("0.05", result.getSortOrder());
    }

    @Test
    void changeSortOrder_rejectsInvalidParentAndCycle() {
        User user = authenticateAsParticipant("testuser");
        Campaign campaign = campaignWith(user);
        StorageNode moving = node(21, campaign, null, "moving", true, "0.2");
        StorageNode child = node(22, campaign, moving, "child", true, "0.1");
        when(storageNodeRepository.findById(21)).thenReturn(Optional.of(moving));
        when(storageNodeRepository.findById(22)).thenReturn(Optional.of(child));
        when(storageNodeRepository.findById(23)).thenReturn(Optional.empty());

        assertNull(storageNodeService.changeSortOrder(updateRequest(21, 22, 0)));
        assertNull(storageNodeService.changeSortOrder(updateRequest(21, 23, 0)));
        verify(storageNodeRepository, never()).save(any(StorageNode.class));
    }

    @Test
    void changeSortOrder_returnsNullForNonParticipant() {
        authenticate("testuser");
        User user = User.builder().id(1).username("testuser").build();
        when(authService.isAuthenticationValid(any())).thenReturn(true);
        when(userService.getUserByUsername("testuser")).thenReturn(user);
        StorageNode node = node(21,
                Campaign.builder().id(10).participants(Map.of()).build(), null, "file", false, "0.2");
        when(storageNodeRepository.findById(21)).thenReturn(Optional.of(node));

        assertNull(storageNodeService.changeSortOrder(updateRequest(21, null, 0)));
        verify(storageNodeRepository, never()).save(any(StorageNode.class));
    }

    @Test
    void updateStorageNode_updatesNameForParticipant() {
        User user = authenticateAsParticipant("testuser");
        StorageNode node = node(20, campaignWith(user), null, "old", true, null);
        when(storageNodeRepository.findById(20)).thenReturn(Optional.of(node));
        when(storageNodeRepository.save(node)).thenReturn(node);

        StorageNode result = storageNodeService.updateStorageNode(updateRequest(20, null, null));

        assertSame(node, result);
        assertEquals("file", result.getName());
    }

    @Test
    void updateStorageNode_returnsNullForMissingOrUnauthorizedNode() {
        authenticateAsParticipant("testuser");
        when(storageNodeRepository.findById(20)).thenReturn(Optional.empty());
        assertNull(storageNodeService.updateStorageNode(updateRequest(20, null, null)));

        StorageNode node = node(21,
                Campaign.builder().id(10).participants(Map.of()).build(), null, "old", true, null);
        when(storageNodeRepository.findById(21)).thenReturn(Optional.of(node));
        assertNull(storageNodeService.updateStorageNode(updateRequest(21, null, null)));
        verify(storageNodeRepository, never()).save(any(StorageNode.class));
    }

    @Test
    void deleteStorageNode_deletesNodeAndDescendants() {
        User user = authenticateAsParticipant("testuser");
        Campaign campaign = campaignWith(user);
        StorageNode root = node(100, campaign, null, "root", true, null);
        StorageNode child = node(101, campaign, root, "child", true, null);
        StorageNode grandchild = node(102, campaign, child, "grandchild", false, null);
        when(storageNodeRepository.findById(100)).thenReturn(Optional.of(root));
        when(storageNodeRepository.findByParentNodeId(100)).thenReturn(List.of(child));
        when(storageNodeRepository.findByParentNodeId(101)).thenReturn(List.of(grandchild));
        when(storageNodeRepository.findByParentNodeId(102)).thenReturn(List.of());

        assertTrue(storageNodeService.deleteStorageNode(100));

        var order = inOrder(storageNodeRepository);
        order.verify(storageNodeRepository).delete(grandchild);
        order.verify(storageNodeRepository).delete(child);
        order.verify(storageNodeRepository).delete(root);
    }

    @Test
    void deleteStorageNode_returnsFalseForMissingOrUnauthorizedNode() {
        authenticateAsParticipant("testuser");
        when(storageNodeRepository.findById(100)).thenReturn(Optional.empty());
        assertFalse(storageNodeService.deleteStorageNode(100));

        StorageNode node = node(101,
                Campaign.builder().id(10).participants(Map.of()).build(), null, "file", false, null);
        when(storageNodeRepository.findById(101)).thenReturn(Optional.of(node));
        assertFalse(storageNodeService.deleteStorageNode(101));
        verify(storageNodeRepository, never()).delete(any(StorageNode.class));
    }

    @Test
    void deleteStorageNode_returnsFalseWithoutAuthentication() {
        assertFalse(storageNodeService.deleteStorageNode(100));
        verifyNoInteractions(storageNodeRepository);
    }

    private User authenticateAsParticipant(String username) {
        authenticate(username);
        User user = User.builder().id(1).username(username).build();
        when(authService.isAuthenticationValid(any())).thenReturn(true);
        when(userService.getUserByUsername(username)).thenReturn(user);
        return user;
    }

    private void authenticate(String username) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(username, "credentials", List.of(() -> "ROLE_USER")));
    }

    private Campaign campaignWith(User user) {
        return Campaign.builder().id(10).participants(Map.of(user, Role.OWNER)).build();
    }

    private StorageNode node(int id, Campaign campaign, StorageNode parent, String name,
                             boolean folder, String sortOrder) {
        return StorageNode.builder().id(id).campaign(campaign).parentNode(parent)
                .name(name).isFolder(folder).sortOrder(sortOrder).build();
    }

    private CreateStorageNodeRequest createRequest(Integer parentId, boolean folder, Integer sortOrder) {
        CreateStorageNodeRequest request = new CreateStorageNodeRequest();
        request.setCampaignId(10);
        request.setParentNodeId(parentId);
        request.setName("file");
        request.setFolder(folder);
        request.setSortOrder(sortOrder);
        return request;
    }

    private UpdateStorageNodeRequest updateRequest(int id, Integer parentId, Integer sortOrder) {
        UpdateStorageNodeRequest request = new UpdateStorageNodeRequest();
        request.setId(id);
        request.setParentNodeId(parentId);
        request.setSortOrder(sortOrder == null ? 0 : sortOrder);
        request.setName("file");
        return request;
    }
}
