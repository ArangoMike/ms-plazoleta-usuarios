package com.pragma.plazoleta.users.infrastructure.input.rest;

import com.pragma.plazoleta.users.application.handler.IUserHandler;
import com.pragma.plazoleta.users.infrastructure.configuration.SecurityConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserRestController.class)
@Import(SecurityConfiguration.class)
class UserRestControllerSecurityTest {

    private static final String OWNERS_URL = "/api/v1/users/owners";
    private static final String VALID_OWNER_JSON = """
            {
              "firstName": "Ana",
              "lastName": "Pérez",
              "documentNumber": "1020304050",
              "phone": "+573005698325",
              "birthDate": "1995-05-20",
              "email": "ana@correo.com",
              "password": "secret123"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IUserHandler userHandler;

    @Test
    void createOwner_withoutToken_returns401() throws Exception {
        mockMvc.perform(post(OWNERS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_OWNER_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createOwner_withOwnerRole_returns403() throws Exception {
        mockMvc.perform(post(OWNERS_URL)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_OWNER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_OWNER_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void createOwner_withAdminRole_returns201() throws Exception {
        mockMvc.perform(post(OWNERS_URL)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_OWNER_JSON))
                .andExpect(status().isCreated());
    }
}