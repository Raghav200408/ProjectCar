package com.Project.ProjectC.config;

import com.Project.ProjectC.security.filter.JwtAuthenticationFilter;
import com.Project.ProjectC.security.jwt.JwtUtil;
import com.Project.ProjectC.security.service.CustomUserDetailsService;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http, JwtUtil jwtUtil, CustomUserDetailsService users) throws Exception {
        return http.csrf(csrf -> csrf.disable())
                .cors(cors -> {})
                .sessionManagement(
                        session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(
                        auth ->
                                // Let error dispatches through: otherwise a 500 is forwarded to
                                // /error without authentication and is hidden as a 401.
                                auth.dispatcherTypeMatchers(DispatcherType.ERROR)
                                        .permitAll()
                                        .requestMatchers(
                                                HttpMethod.POST,
                                                "/api/users/register/customer",
                                                "/api/users/register/manager",
                                                "/api/users/register/technician",
                                                "/api/auth/login")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.POST, "/api/auth/google")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.POST,"/api/auth/forgot-password","/api/auth/reset-password").permitAll()
                                        .requestMatchers(HttpMethod.POST,"/api/auth/change-password").authenticated()
                                        .requestMatchers(HttpMethod.GET, "/api/auth/me")
                                        .authenticated()
                                        .requestMatchers("/api/notifications", "/api/notifications/**")
                                        .authenticated()
                                        .requestMatchers(
                                                HttpMethod.GET,
                                                "/api/users",
                                                "/api/users/*",
                                                "/api/users/*/manager-profile",
                                                "/api/bookingAssignments/**",
                                                "/api/users/*/technician-profile",
                                                "/api/bookingAssignments/history")
                                        .permitAll()
                                        .requestMatchers(
                                                HttpMethod.PUT,
                                                "/api/users/*")
                                        .hasRole("MANAGER")
                                        .requestMatchers(HttpMethod.PUT,
                                                "/api/users/customer/*",
                                                "/api/users/manager/*",
                                                "/api/users/technician/*",
                                                "/api/users/*/manager-profile",
                                                "/api/users/*/technician-profile")
                                        .authenticated()
                                        .requestMatchers(HttpMethod.POST, "/api/vehicles")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.POST, "/api/vehicles/*/report")
                                        .permitAll()
                                        .requestMatchers(
                                                HttpMethod.GET, "/api/vehicles", "/api/vehicles/*")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.PUT, "/api/vehicles/*")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.POST, "/api/serviceCatalogs", "/api/services")
                                        .hasRole("MANAGER")
                                        .requestMatchers(HttpMethod.GET, "/api/serviceCatalogs/management", "/api/services/management")
                                        .hasRole("MANAGER")
                                        .requestMatchers(
                                                HttpMethod.GET,
                                                "/api/serviceCatalogs",
                                                "/api/serviceCatalogs/*",
                                                "/api/services",
                                                "/api/services/*")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.PUT, "/api/serviceCatalogs/*", "/api/services/*")
                                        .hasRole("MANAGER")
                                        .requestMatchers(HttpMethod.POST, "/api/bookings")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.POST, "/api/bookingAssignments")
                                        .hasRole("MANAGER")
                                        .requestMatchers(HttpMethod.POST, "/api/bookingParts")
                                        .hasRole("MANAGER")
                                        .requestMatchers(HttpMethod.PUT, "/api/bookingParts/*/status")
                                        .hasRole("MANAGER")
                                        .requestMatchers(HttpMethod.PUT, "/api/bookingParts/*/work-status")
                                        .hasAnyRole("TECHNICIAN", "MANAGER")
                                        .requestMatchers(HttpMethod.PUT, "/api/bookingParts/*/approval")
                                        .hasRole("CUSTOMER")
                                        .requestMatchers(HttpMethod.POST, "/api/invoices/booking/*", "/api/invoices/*/finalize")
                                        .hasRole("MANAGER")
                                        .requestMatchers(HttpMethod.POST, "/api/invoices/booking/*/new")
                                        .hasRole("MANAGER")
                                        .requestMatchers(HttpMethod.GET, "/api/invoices/booking/*")
                                        .hasRole("MANAGER")
                                        .requestMatchers(HttpMethod.PUT, "/api/invoices/*")
                                        .hasRole("MANAGER")
                                        .requestMatchers(HttpMethod.GET, "/api/invoices/mine")
                                        .hasRole("CUSTOMER")
                                        .requestMatchers(HttpMethod.GET, "/api/invoices/*")
                                        .hasAnyRole("CUSTOMER", "MANAGER")
                                        .requestMatchers(HttpMethod.GET, "/api/bookingParts")
                                        .hasAnyRole("MANAGER", "TECHNICIAN")
                                        .requestMatchers(HttpMethod.GET, "/api/bookingParts/options")
                                        .hasRole("MANAGER")
                                        .requestMatchers(HttpMethod.GET, "/api/bookings/*/progress")
                                        .hasAnyRole("MANAGER", "CUSTOMER")
                                        .requestMatchers(
                                                HttpMethod.GET,
                                                "/api/bookings",
                                                "/api/bookings/*",
                                                "/api/bookings/*/details",
                                                "/api/bookingAssignments",
                                                "/api/bookingAssignments/*")
                                        .permitAll()
                                        .requestMatchers(
                                                HttpMethod.PUT,
                                                "/api/bookings/*",
                                                "/api/bookingAssignments/*")
                                        .permitAll()                                        .requestMatchers(
                                                HttpMethod.GET,
                                                "/api/inspectionChecklists/**",
                                                "/api/inspectionChecklistItems/**",
                                                "/api/bookingInspections/**")
                                        .permitAll()
                                        .requestMatchers(
                                                "/api/inspectionChecklists/**",
                                                "/api/inspectionChecklistItems/**")
                                        .hasRole("MANAGER")
                                        .requestMatchers(
                                                "/api/serviceChecklists/**",
                                                "/api/serviceChecklistItems/**")
                                        .hasRole("MANAGER")
                                        .requestMatchers(HttpMethod.PATCH, "/api/bookingInspections/*/result")
                                        .hasRole("MANAGER")
                                        .requestMatchers("/api/bookingInspections/**")
                                        .permitAll()
                                        .requestMatchers(
                                                HttpMethod.GET,
                                                "/api/inspections",
                                                "/api/inspections/**")
                                        .hasAnyRole("CUSTOMER", "MANAGER", "TECHNICIAN")
                                        .requestMatchers(HttpMethod.PUT, "/api/bookings/*/reschedule")
                                        .hasAnyRole("MANAGER", "CUSTOMER")
                                        .requestMatchers(HttpMethod.PUT, "/api/bookings/*/status")
                                        .hasAnyRole("MANAGER","TECHNICIAN")
                                        .requestMatchers(HttpMethod.GET, "/api/technicians/schedule")
                                        .hasRole("MANAGER")
                                        .requestMatchers(HttpMethod.GET, "/api/holidays/*/bookings")
                                        .hasRole("MANAGER")
                                        .requestMatchers(HttpMethod.GET, "/api/holidays")
                                        .authenticated()
                                        .requestMatchers(HttpMethod.POST, "/api/holidays")
                                        .hasRole("MANAGER")
                                        .requestMatchers(HttpMethod.DELETE, "/api/holidays/*")
                                        .hasRole("MANAGER")
                                        .requestMatchers("/api/attendance", "/api/attendance/**")
                                        .hasRole("MANAGER")
                                        .requestMatchers(
                                                HttpMethod.POST,
                                                "/api/bookings/*/inspection-media",
                                                "/api/bookings/*/inspection-media/upload-signature")
                                        .hasAnyRole("TECHNICIAN", "MANAGER")
                                        .requestMatchers(HttpMethod.GET, "/api/bookings/*/inspection-media")
                                        .hasAnyRole("MANAGER", "TECHNICIAN", "CUSTOMER")
                                        .requestMatchers(HttpMethod.DELETE, "/api/inspection-media/*")
                                        .hasAnyRole("MANAGER", "TECHNICIAN")
                                        .anyRequest()
                                        .denyAll())
                .exceptionHandling(
                        exceptions ->
                                exceptions
                                        .authenticationEntryPoint(
                                                (request, response, exception) -> {
                                                    response.setStatus(401);
                                                    response.setContentType("application/json");
                                                    response.getWriter()
                                                            .write(
                                                                    "{\"message\":\"Authentication"
                                                                            + " required.\"}");
                                                })
                                        .accessDeniedHandler(
                                                (request, response, exception) -> {
                                                    response.setStatus(403);
                                                    response.setContentType("application/json");
                                                    response.getWriter()
                                                            .write(
                                                                    "{\"message\":\"Access"
                                                                            + " denied.\"}");
                                                }))
                .addFilterBefore(
                        new JwtAuthenticationFilter(jwtUtil, users),
                        UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}
