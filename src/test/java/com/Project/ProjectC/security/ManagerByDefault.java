package com.Project.ProjectC.security;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import org.springframework.boot.test.autoconfigure.web.servlet.MockMvcBuilderCustomizer;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

/** Sends every request as a manager, for controller tests that are not about access. */
@TestConfiguration
public class ManagerByDefault {
    @Bean
    MockMvcBuilderCustomizer managerRequests() {
        return builder ->
                builder.defaultRequest(get("/").with(user(TestUsers.user(1000L, "manager"))));
    }
}
