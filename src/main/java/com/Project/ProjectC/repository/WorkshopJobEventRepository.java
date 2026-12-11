package com.Project.ProjectC.repository;
import com.Project.ProjectC.entity.WorkshopJobEvent;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkshopJobEventRepository extends JpaRepository<WorkshopJobEvent, Long> {
    Page<WorkshopJobEvent> findByJob_Id(Long jobId, Pageable pageable);
}
