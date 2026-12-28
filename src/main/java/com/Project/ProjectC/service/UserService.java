package com.Project.ProjectC.service;

import com.Project.ProjectC.entity.*;
import com.Project.ProjectC.model.*;
import com.Project.ProjectC.repository.*;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final ManagerProfileRepository managers;
    private final TechnicianProfileRepository technicians;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponseDTO registerCustomer(CustomerRegisterRequestDTO request) {
        return new UserResponseDTO(createUser(request, "customer"));
    }

    @Transactional
    public UserResponseDTO registerManager(ManagerRegisterRequestDTO request) {
        String code = request.getEmployeeCode().trim();
        if (managers.existsByEmployeeCode(code))
            throw conflict("Manager employee code already exists.");
        User user = createUser(request, "manager");
        ManagerProfile profile = new ManagerProfile();
        profile.setUser(user);
        profile.setEmployeeCode(code);
        profile.setJoiningDate(request.getJoiningDate());
        profile.setDesignation(clean(request.getDesignation()));
        profile.setDepartment(clean(request.getDepartment()));
        managers.saveAndFlush(profile);
        return new UserResponseDTO(user);
    }

    @Transactional
    public UserResponseDTO registerTechnician(TechnicianRegisterRequestDTO request) {
        String code = request.getEmployeeCode().trim();
        if (technicians.existsByEmployeeCode(code))
            throw conflict("Technician employee code already exists.");
        User user = createUser(request, "technician");
        TechnicianProfile profile = new TechnicianProfile();
        profile.setUser(user);
        profile.setEmployeeCode(code);
        profile.setJoiningDate(request.getJoiningDate());
        profile.setSpecialization(clean(request.getSpecialization()));
        profile.setExperienceYears(request.getExperienceYears());
        technicians.saveAndFlush(profile);
        return new UserResponseDTO(user);
    }

    private User createUser(RegisterRequestDTO request, String roleName) {
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is required.");
        }
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT),
                phone = clean(request.getPhone());
        if (users.existsByEmailIgnoreCaseAndDeletedAtIsNull(email))
            throw conflict("Email already registered.");
        if (phone != null && users.existsByPhoneAndDeletedAtIsNull(phone))
            throw conflict("Phone already registered.");
        Role role =
                roles.findByName(roleName)
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.SERVICE_UNAVAILABLE,
                                                "Required role is not configured."));
        User user = new User();
        user.setRole(role);
        user.setFirstName(request.getFirstName().trim());
        user.setLastName(clean(request.getLastName()));
        user.setEmail(email);
        user.setPhone(phone);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        return users.saveAndFlush(user);
    }

    private ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    @Transactional(readOnly = true)
    public Page<UserResponseDTO> listUsers(String role, String status, int page, int size) {
        Page<User> found =
                users.search(role, status, PageRequest.of(page, size, Sort.by("id").ascending()));
        if (!"technician".equals(role) || found.isEmpty()) {
            return found.map(UserResponseDTO::new);
        }
        java.util.List<Long> ids = found.getContent().stream().map(User::getId).toList();
        java.util.Map<Long, com.Project.ProjectC.entity.TechnicianProfile> profiles =
                technicians.findByUser_IdIn(ids).stream()
                        .collect(
                                java.util.stream.Collectors.toMap(
                                        profile -> profile.getUser().getId(), profile -> profile));
        return found.map(
                user -> {
                    com.Project.ProjectC.entity.TechnicianProfile profile =
                            profiles.get(user.getId());
                    return profile == null
                            ? new UserResponseDTO(user)
                            : new UserResponseDTO(user, profile);
                });
    }

    @Transactional(readOnly = true)
    public UserResponseDTO getUser(Long userId) {
        User user = findUser(userId);
        if ("manager".equals(user.getRole().getName())) {
            return managers.findByUser_Id(userId)
                    .map(profile -> new UserResponseDTO(user, profile))
                    .orElseGet(() -> new UserResponseDTO(user));
        }
        if ("technician".equals(user.getRole().getName())) {
            return technicians
                    .findByUser_Id(userId)
                    .map(profile -> new UserResponseDTO(user, profile))
                    .orElseGet(() -> new UserResponseDTO(user));
        }
        return new UserResponseDTO(user);
    }

    @Transactional
    public UserResponseDTO updateUser(Long userId, RegisterRequestDTO request) {
        User user = lockUser(userId);
        if ("customer".equals(user.getRole().getName())
                && !user.getEmail().equalsIgnoreCase(request.getEmail().trim()))
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Verify your new email before changing it.");
        applyUserUpdates(user, request);
        return new UserResponseDTO(users.saveAndFlush(user));
    }

    @Transactional
    public UserResponseDTO updateCustomer(Long userId, CustomerRegisterRequestDTO request) {
        User user = lockUser(userId);
        requireRole(user, "customer");
        if (!user.getEmail().equalsIgnoreCase(request.getEmail().trim()))
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Verify your new email before changing it.");
        applyUserUpdates(user, request);
        return new UserResponseDTO(users.saveAndFlush(user));
    }

    @Transactional
    public UserResponseDTO changeVerifiedEmail(Long userId, String email) {
        User user = lockUser(userId);
        requireRole(user, "customer");
        if (!"active".equals(user.getStatus()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account unavailable.");
        if (users.existsByEmailIgnoreCaseAndDeletedAtIsNullAndIdNot(email, userId))
            throw conflict("Email already registered.");
        user.setGoogleSubject(null);
        user.setEmail(email);
        return new UserResponseDTO(users.saveAndFlush(user));
    }

    private void applyUserUpdates(User user, RegisterRequestDTO request) {
        Long userId = user.getId();
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        String phone = clean(request.getPhone());
        if (users.existsByEmailIgnoreCaseAndDeletedAtIsNullAndIdNot(email, userId))
            throw conflict("Email already registered.");
        if (phone != null && users.existsByPhoneAndDeletedAtIsNullAndIdNot(phone, userId))
            throw conflict("Phone already registered.");
        user.setFirstName(request.getFirstName().trim());
        user.setLastName(clean(request.getLastName()));
        user.setEmail(email);
        user.setPhone(phone);
        if (request.getStatus() != null) {
            user.setStatus(request.getStatus());
        }
    }

    @Transactional(readOnly = true)
    public UserResponseDTO getManagerProfile(Long userId) {
        requireRole(findUser(userId), "manager");
        ManagerProfile profile = managerProfile(userId);
        return new UserResponseDTO(profile.getUser(), profile);
    }

    @Transactional(readOnly = true)
    public UserResponseDTO getTechnicianProfile(Long userId) {
        User user = findUser(userId);
        String role = user.getRole().getName();
        if (!"technician".equals(role) && !"manager".equals(role)) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.FORBIDDEN,
                    "A technician profile is required.");
        }
        TechnicianProfile profile = technicianProfile(userId);
        return new UserResponseDTO(profile.getUser(), profile);
    }

    @Transactional
    public UserResponseDTO updateManagerProfile(Long userId, ManagerRegisterRequestDTO request) {
        User user = lockUser(userId);
        requireRole(user, "manager");
        ManagerProfile profile = managerProfile(userId);
        String code = request.getEmployeeCode().trim();
        if (managers.existsByEmployeeCodeAndIdNot(code, profile.getId()))
            throw conflict("Manager employee code already exists.");
        applyUserUpdates(user, request);
        profile.setEmployeeCode(code);
        profile.setJoiningDate(request.getJoiningDate());
        profile.setDesignation(clean(request.getDesignation()));
        profile.setDepartment(clean(request.getDepartment()));
        users.saveAndFlush(user);
        managers.saveAndFlush(profile);
        return new UserResponseDTO(profile.getUser(), profile);
    }

    @Transactional
    public UserResponseDTO updateTechnicianProfile(
            Long userId, TechnicianRegisterRequestDTO request) {
        User user = lockUser(userId);
        requireRole(user, "technician");
        TechnicianProfile profile = technicianProfile(userId);
        String code = request.getEmployeeCode().trim();
        if (technicians.existsByEmployeeCodeAndIdNot(code, profile.getId()))
            throw conflict("Technician employee code already exists.");
        applyUserUpdates(user, request);
        profile.setEmployeeCode(code);
        profile.setJoiningDate(request.getJoiningDate());
        profile.setSpecialization(clean(request.getSpecialization()));
        profile.setExperienceYears(request.getExperienceYears());
        if (request.getAvailabilityStatus() != null) {
            profile.setAvailabilityStatus(request.getAvailabilityStatus());
        }
        users.saveAndFlush(user);
        technicians.saveAndFlush(profile);
        return new UserResponseDTO(profile.getUser(), profile);
    }

    private User findUser(Long id) {
        return users.findByIdAndDeletedAtIsNull(id).orElseThrow(() -> notFound("User not found."));
    }

    private User lockUser(Long id) {
        return users.findForUpdate(id).orElseThrow(() -> notFound("User not found."));
    }

    private ManagerProfile managerProfile(Long id) {
        return managers.findByUser_Id(id).orElseThrow(() -> notFound("Manager profile not found."));
    }

    private TechnicianProfile technicianProfile(Long id) {
        return technicians
                .findByUser_Id(id)
                .orElseThrow(() -> notFound("Technician profile not found."));
    }

    private void requireRole(User user, String role) {
        if (!role.equals(user.getRole().getName()))
            throw notFound("User does not have a " + role + " profile.");
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }
}
