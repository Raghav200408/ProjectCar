package com.Project.ProjectC.repository;

import com.Project.ProjectC.entity.TechnicianProfile;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TechnicianProfileRepository extends JpaRepository<TechnicianProfile, Long> {
    java.util.Optional<TechnicianProfile> findByUser_Id(Long userId);

    boolean existsByEmployeeCodeAndIdNot(String employeeCode, Long id);

    boolean existsByEmployeeCode(String employeeCode);
}
