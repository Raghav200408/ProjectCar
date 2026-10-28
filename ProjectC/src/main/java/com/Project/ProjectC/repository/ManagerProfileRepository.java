package com.Project.ProjectC.repository;

import com.Project.ProjectC.entity.ManagerProfile;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ManagerProfileRepository extends JpaRepository<ManagerProfile, Long> {
    java.util.Optional<ManagerProfile> findByUser_Id(Long userId);

    boolean existsByEmployeeCodeAndIdNot(String employeeCode, Long id);

    boolean existsByEmployeeCode(String employeeCode);
}
