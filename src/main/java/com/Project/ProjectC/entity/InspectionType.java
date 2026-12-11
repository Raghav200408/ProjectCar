package com.Project.ProjectC.entity;

/**
 * Kind of an inspection row. Stored as lowercase text in inspections.type.
 * <ul>
 *   <li>{@code inspection} - vehicle inspection checklists (for example, Periodic General Service).</li>
 *   <li>{@code service} - service work checklists (for example, Engine Oil Replacement).</li>
 *   <li>{@code completion} - the job completion checklist, shared by all jobs.</li>
 * </ul>
 */
public enum InspectionType {
    inspection,
    service,
    completion
}
