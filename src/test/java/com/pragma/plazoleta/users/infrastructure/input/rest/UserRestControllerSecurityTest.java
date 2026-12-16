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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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

    private static final String EMPLOYEES_URL = "/api/v1/users/employees";
    private static final String VALID_EMPLOYEE_JSON = """
            {
              "firstName": "Luis",
              "lastName": "Gómez",
              "documentNumber": "1122334455",
              "phone": "+573001112233",
              "email": "luis@correo.com",
              "password": "secret123"
            }
            """;

    private static final String CUSTOMERS_URL = "/api/v1/users/customers";
    private static final String VALID_CUSTOMER_JSON = """
            {
              "firstName": "Carla",
              "lastName": "Ríos",
              "documentNumber": "5566778899",
              "phone": "+573009998877",
              "email": "carla@correo.com",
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

    @Test
    void createEmployee_withAdminRole_returns403() throws Exception {
        mockMvc.perform(post(EMPLOYEES_URL)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_EMPLOYEE_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void createEmployee_withOwnerRole_returns201() throws Exception {
        mockMvc.perform(post(EMPLOYEES_URL)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_OWNER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_EMPLOYEE_JSON))
                .andExpect(status().isCreated());
    }

    @Test
    void deleteEmployee_withEmployeeRole_returns403() throws Exception {
        mockMvc.perform(delete(EMPLOYEES_URL + "/10")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_EMPLOYEE"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void deleteEmployee_withOwnerRole_returns204() throws Exception {
        mockMvc.perform(delete(EMPLOYEES_URL + "/10")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_OWNER"))))
                .andExpect(status().isNoContent());
    }

    @Test
    void createCustomer_withoutToken_returns201() throws Exception {
        mockMvc.perform(post(CUSTOMERS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_CUSTOMER_JSON))
                .andExpect(status().isCreated());
    }

    @Test
    void createCustomer_withInvalidData_returns400() throws Exception {
        mockMvc.perform(post(CUSTOMERS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_CUSTOMER_JSON.replace("+573009998877", "+57300999887766")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getUser_withoutToken_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/users/1"))
                .andExpect(status().isUnauthorized());
    }
}