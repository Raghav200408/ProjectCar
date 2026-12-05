package com.Project.ProjectC.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "inspection_checklist_item_reasons")
@Getter
@Setter
public class InspectionChecklistItemReason {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "checklist_item_id", nullable = false)
    private InspectionChecklistItem checklistItem;

    @Column(name = "measurable", nullable = false)
    private boolean measurable;

    @Column(name = "reason", nullable = false, columnDefinition = "text")
    private String reason;

    @Column(name = "units", columnDefinition = "text")
    private String units;

    @Column(name = "active", nullable = false)
    private boolean active = true;
}
