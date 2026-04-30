package io.github.artsobol.tasktimetrackerapi.feature.auth.auth.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.artsobol.tasktimetrackerapi.feature.auth.auth.dto.request.RegistrationRequest;
import io.github.artsobol.tasktimetrackerapi.feature.auth.auth.dto.request.SessionMetadata;
import io.github.artsobol.tasktimetrackerapi.feature.auth.auth.dto.response.AuthResponse;
import io.github.artsobol.tasktimetrackerapi.feature.auth.auth.dto.response.UserInfo;
import io.github.artsobol.tasktimetrackerapi.feature.auth.auth.service.RegistrationService;
import io.github.artsobol.tasktimetrackerapi.feature.auth.auth.support.DeviceInfo;
import io.github.artsobol.tasktimetrackerapi.feature.auth.auth.support.UserAgentService;
import io.github.artsobol.tasktimetrackerapi.feature.user.entity.Role;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("RegistrationController tests")
class RegistrationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private RegistrationService registrationService;

    @MockitoBean
    private UserAgentService userAgentService;

    @Test
    @DisplayName("POST /auth/register returns 201 and refresh cookie")
    void register_shouldReturn201_andSetCookie() throws Exception {
        RegistrationRequest request = new RegistrationRequest("user", "user@mail.com", "Password1!", "Password1!");
        AuthResponse response = new AuthResponse("at", "rt", new UserInfo(1L, "user", Role.USER));

        when(userAgentService.parse(eq("JUnit"))).thenReturn(new DeviceInfo("b", "1", "pc"));
        when(registrationService.register(eq(request), org.mockito.ArgumentMatchers.any(SessionMetadata.class))).thenReturn(response);

        ArgumentCaptor<SessionMetadata> metadataCaptor = ArgumentCaptor.forClass(SessionMetadata.class);

        mockMvc.perform(post("/auth/register")
                        .header(HttpHeaders.USER_AGENT, "JUnit")
                        .with(r -> {
                            r.setRemoteAddr("5.6.7.8");
                            return r;
                        })
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.SET_COOKIE, org.hamcrest.Matchers.containsString("refresh_token=rt")))
                .andExpect(jsonPath("$.accessToken").value("at"));

        verify(registrationService).register(eq(request), metadataCaptor.capture());
        SessionMetadata meta = metadataCaptor.getValue();
        assertThat(meta.ipAddress()).isEqualTo("5.6.7.8");
        assertThat(meta.userAgent()).isEqualTo("JUnit");
        assertThat(meta.deviceName()).isEqualTo("pc");
    }

    @Test
    @DisplayName("POST /auth/register returns 400 for invalid body")
    void register_shouldReturn400_whenInvalidBody() throws Exception {
        // username blank triggers validation error
        String invalidJson = "{\"username\":\"\",\"email\":\"not-an-email\",\"password\":\"\",\"confirmPassword\":\"\"}";

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }
}

