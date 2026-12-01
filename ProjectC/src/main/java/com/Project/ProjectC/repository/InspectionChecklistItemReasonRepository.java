package com.Project.ProjectC.repository;

import com.Project.ProjectC.entity.InspectionChecklistItemReason;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface InspectionChecklistItemReasonRepository
        extends JpaRepository<InspectionChecklistItemReason, Long> {

    void deleteByChecklistItem_Id(Long itemId);

    @Query("""
            select r from InspectionChecklistItemReason r
            where r.checklistItem.id in :itemIds
            order by r.checklistItem.id asc, r.id asc
            """)
    List<InspectionChecklistItemReason> findByChecklistItemIds(
            @Param("itemIds") List<Long> itemIds);
}
