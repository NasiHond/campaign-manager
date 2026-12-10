package com.fhict.campaignmanager.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "notes",
        uniqueConstraints = @UniqueConstraint(name = "uk_note_storage_node",
                columnNames = {"storage_node_id"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NoteEntity {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "storage_node_id", nullable = false)
    private StorageNodeEntity storageNode;
    @Column(name = "content", columnDefinition = "TEXT")
    private  String content;
}
