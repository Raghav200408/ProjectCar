package com.Project.ProjectC.security;

import com.Project.ProjectC.repository.BookingAssignmentRepository;
import com.Project.ProjectC.repository.BookingRepository;
import com.Project.ProjectC.repository.VehicleRepository;
import com.Project.ProjectC.security.service.CustomUserDetails;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.stereotype.Component;

import java.util.function.BiPredicate;

/**
 * Who may reach which record. Managers may reach everything, technicians may read workshop data,
 * and customers may only reach their own account, vehicles and bookings.
 */
@Component
@RequiredArgsConstructor
public class AccessRules {
    private final VehicleRepository vehicles;
    private final BookingRepository bookings;
    private final BookingAssignmentRepository assignments;

    /** The account in the path is the caller's own, or the caller is a manager. */
    public AuthorizationManager<RequestAuthorizationContext> selfOrManager() {
        return rule((user, request) -> isManager(user) || user.getUserId().equals(pathId(request)));
    }

    /** Staff, the account's owner, or a customer whose booking this technician works on. */
    public AuthorizationManager<RequestAuthorizationContext> readUser() {
        return rule((user, request) -> isStaff(user)
                || user.getUserId().equals(pathId(request))
                || assignments.existsByBooking_Customer_IdAndTechnicianProfile_User_Id(
                        user.getUserId(), pathId(request)));
    }

    /** Staff, or a customer filtering a list by their own customerId. */
    public AuthorizationManager<RequestAuthorizationContext> staffOrOwnCustomerId() {
        return rule((user, request) ->
                isStaff(user) || user.getUserId().equals(parameterId(request, "customerId")));
    }

    /** Staff, or a customer filtering a list by one of their own bookings. */
    public AuthorizationManager<RequestAuthorizationContext> staffOrOwnBookingId() {
        return rule((user, request) ->
                isStaff(user) || ownsBooking(user, parameterId(request, "bookingId")));
    }

    public AuthorizationManager<RequestAuthorizationContext> staffOrVehicleOwner() {
        return rule((user, request) -> isStaff(user) || ownsVehicle(user, pathId(request)));
    }

    public AuthorizationManager<RequestAuthorizationContext> managerOrVehicleOwner() {
        return rule((user, request) -> isManager(user) || ownsVehicle(user, pathId(request)));
    }

    public AuthorizationManager<RequestAuthorizationContext> staffOrBookingOwner() {
        return rule((user, request) -> isStaff(user) || ownsBooking(user, pathId(request)));
    }

    public AuthorizationManager<RequestAuthorizationContext> managerOrBookingOwner() {
        return rule((user, request) -> isManager(user) || ownsBooking(user, pathId(request)));
    }

    /** A manager, or the technician the assignment belongs to. */
    public AuthorizationManager<RequestAuthorizationContext> managerOrAssignedTechnician() {
        return rule((user, request) -> isManager(user)
                || (pathId(request) != null
                        && assignments.existsByIdAndTechnicianProfile_User_Id(
                                pathId(request), user.getUserId())));
    }

    /** For customerId in a request body, which the URL rules cannot see. */
    public static void requireOwnCustomerId(Long customerId) {
        CustomUserDetails user = currentUser();
        if (!isManager(user) && !user.getUserId().equals(customerId)) {
            throw new AccessDeniedException("Not your account.");
        }
    }

    public static boolean callerIsCustomer() {
        return !isStaff(currentUser());
    }

    private boolean ownsVehicle(CustomUserDetails user, Long vehicleId) {
        return vehicleId != null && vehicles.existsByIdAndCustomer_Id(vehicleId, user.getUserId());
    }

    private boolean ownsBooking(CustomUserDetails user, Long bookingId) {
        return bookingId != null && bookings.existsByIdAndCustomer_Id(bookingId, user.getUserId());
    }

    private static AuthorizationManager<RequestAuthorizationContext> rule(
            BiPredicate<CustomUserDetails, RequestAuthorizationContext> allowed) {
        return (authentication, request) -> {
            Authentication caller = authentication.get();
            return new AuthorizationDecision(caller != null
                    && caller.getPrincipal() instanceof CustomUserDetails user
                    && allowed.test(user, request));
        };
    }

    private static CustomUserDetails currentUser() {
        Authentication caller = SecurityContextHolder.getContext().getAuthentication();
        if (caller != null && caller.getPrincipal() instanceof CustomUserDetails user) return user;
        throw new AccessDeniedException("Authentication required.");
    }

    private static boolean isManager(CustomUserDetails user) {
        return hasRole(user, "ROLE_MANAGER");
    }

    private static boolean isStaff(CustomUserDetails user) {
        return isManager(user) || hasRole(user, "ROLE_TECHNICIAN");
    }

    private static boolean hasRole(CustomUserDetails user, String role) {
        return user.getAuthorities().stream().anyMatch(a -> role.equals(a.getAuthority()));
    }

    private static Long pathId(RequestAuthorizationContext request) {
        return parse(request.getVariables().get("id"));
    }

    private static Long parameterId(RequestAuthorizationContext request, String name) {
        // A repeated parameter could be read differently by the controller, so refuse it.
        String[] values = request.getRequest().getParameterValues(name);
        return values == null || values.length != 1 ? null : parse(values[0]);
    }

    private static Long parse(String value) {
        try {
            return value == null ? null : Long.valueOf(value);
        } catch (NumberFormatException exception) {
            return null;
        }
    }
}
