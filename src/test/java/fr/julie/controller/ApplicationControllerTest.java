package fr.julie.controller;

import fr.julie.ApplicationNotFoundException;
import fr.julie.Status;
import fr.julie.config.SecurityConfig;
import fr.julie.dto.ApplicationResponse;
import fr.julie.service.ApplicationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ApplicationController.class)
@Import(SecurityConfig.class)
class ApplicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ApplicationService service;

    @Test
    void getAllApplications_returnsApplications() throws Exception {
        ApplicationResponse applicationResponse = new ApplicationResponse(
                1,
                "XWiki",
                "Paris",
                true,
                "Développeuse Java",
                Status.SENT,
                3,
                "Pas encore"
        );

        when(service.getAllApplications(isNull(), any(Pageable.class))).thenReturn(new PageImpl<>(List.of(
                applicationResponse)));
        mockMvc.perform(get("/api/applications").with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].companyName").value("XWiki"))
                .andExpect(jsonPath("$.content[0].position").value("Développeuse Java"));
    }

    @Test
    void getApplicationById_unknowId_returnsNotFound() throws Exception {
        ApplicationNotFoundException exception = new ApplicationNotFoundException(
                "Aucune candidature trouvée pour l'id 999");

        when(service.getApplicationById(999)).thenThrow(exception);
        mockMvc.perform(get("/api/applications/999").with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Aucune candidature trouvée pour l'id 999"));
    }

    @Test
    void createApplication_invalidRequest_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/applications").with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "companyName": "",
                                  "city": "Nantes",
                                  "remote": false,
                                  "position": "Dev",
                                  "status": "SENT",
                                  "daysSinceApplication": -1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message", containsString("companyName")))
                .andExpect(jsonPath("$.message", containsString("daysSinceApplication")));
    }

    @Test
    void getAllApplications_withoutToken_returnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/application"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createApplication_withUserRole_returnsForbidden() throws Exception {
        mockMvc.perform(post("/api/applications")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }
}
