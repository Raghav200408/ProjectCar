package com.Project.ProjectC.repository;

import com.Project.ProjectC.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    java.util.Optional<User> findByGoogleSubjectAndDeletedAtIsNull(String googleSubject);
    java.util.List<User> findByRole_NameAndStatusAndDeletedAtIsNull(String role, String status);
    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = "role")
    java.util.Optional<User> findByIdAndDeletedAtIsNull(Long id);

    @org.springframework.data.jpa.repository.Lock(
            jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query(
            "select u from User u where u.id = :id and u.deletedAt is null")
    java.util.Optional<User> findForUpdate(
            @org.springframework.data.repository.query.Param("id") Long id);

    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = "role")
    @org.springframework.data.jpa.repository.Query(
            """
            select u from User u where u.deletedAt is null
            and (:role is null or u.role.name = :role)
            and (:status is null or u.status = :status)
            """)
    org.springframework.data.domain.Page<User> search(
            @org.springframework.data.repository.query.Param("role") String role,
            @org.springframework.data.repository.query.Param("status") String status,
            org.springframework.data.domain.Pageable pageable);

    boolean existsByEmailIgnoreCaseAndDeletedAtIsNullAndIdNot(String email, Long id);

    boolean existsByPhoneAndDeletedAtIsNullAndIdNot(String phone, Long id);

    boolean existsByEmailIgnoreCaseAndDeletedAtIsNull(String email);

    boolean existsByPhoneAndDeletedAtIsNull(String phone);

    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = "role")
    java.util.Optional<User> findByEmailIgnoreCaseAndDeletedAtIsNull(String email);
}
