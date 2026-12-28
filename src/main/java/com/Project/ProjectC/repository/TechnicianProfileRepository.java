package com.Project.ProjectC.repository;

import com.Project.ProjectC.entity.TechnicianProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TechnicianProfileRepository extends JpaRepository<TechnicianProfile, Long> {
    java.util.Optional<TechnicianProfile> findByUser_Id(Long userId);

    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = {"user"})
    java.util.List<TechnicianProfile> findByUser_IdIn(java.util.Collection<Long> userIds);

    boolean existsByEmployeeCodeAndIdNot(String employeeCode, Long id);

    boolean existsByEmployeeCode(String employeeCode);

    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = {"user"})
    @org.springframework.data.jpa.repository.Query(
            "select t from TechnicianProfile t where t.user.status = 'active'"
                    + " order by lower(t.user.firstName), lower(t.user.lastName)")
    java.util.List<TechnicianProfile> findAllActiveWithUser();

    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = {"user"})
    java.util.Optional<TechnicianProfile> findWithUserById(Long id);
}
