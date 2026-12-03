package com.Project.ProjectC.repository;

import com.Project.ProjectC.entity.Inspections;
import com.Project.ProjectC.entity.InspectionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InspectionRepository extends JpaRepository<Inspections,Long> {
    Optional<Inspections> findById(Long id);
    Optional<Inspections> findFirstByType(InspectionType type);
}
