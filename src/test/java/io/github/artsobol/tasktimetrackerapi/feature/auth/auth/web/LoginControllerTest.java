package io.github.artsobol.tasktimetrackerapi.feature.auth.auth.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.artsobol.tasktimetrackerapi.feature.auth.auth.dto.request.LoginRequest;
import io.github.artsobol.tasktimetrackerapi.feature.auth.auth.dto.request.SessionMetadata;
import io.github.artsobol.tasktimetrackerapi.feature.auth.auth.dto.response.AuthResponse;
import io.github.artsobol.tasktimetrackerapi.feature.auth.auth.dto.response.UserInfo;
import io.github.artsobol.tasktimetrackerapi.feature.auth.auth.service.LoginService;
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
@DisplayName("LoginController tests")
class LoginControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private LoginService loginService;

    @MockitoBean
    private UserAgentService userAgentService;

    @Test
    @DisplayName("POST /auth/login returns 201, body and refresh cookie")
    void login_shouldReturn201_andSetCookie() throws Exception {
        LoginRequest request = new LoginRequest("user", "pass");
        AuthResponse response = new AuthResponse("at", "rt", new UserInfo(1L, "user", Role.USER));

        when(userAgentService.parse(eq("JUnit"))).thenReturn(new DeviceInfo("b", "1", "pc"));
        when(loginService.login(eq(request), org.mockito.ArgumentMatchers.any(SessionMetadata.class))).thenReturn(response);

        ArgumentCaptor<SessionMetadata> metadataCaptor = ArgumentCaptor.forClass(SessionMetadata.class);

        mockMvc.perform(post("/auth/login")
                        .header(HttpHeaders.USER_AGENT, "JUnit")
                        .with(r -> {
                            r.setRemoteAddr("1.2.3.4");
                            return r;
                        })
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, org.hamcrest.Matchers.containsString("refresh_token=rt")))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, org.hamcrest.Matchers.containsString("Path=/auth")))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, org.hamcrest.Matchers.containsString("HttpOnly")))
                .andExpect(jsonPath("$.accessToken").value("at"));

        verify(loginService).login(eq(request), metadataCaptor.capture());
        SessionMetadata meta = metadataCaptor.getValue();
        assertThat(meta.ipAddress()).isEqualTo("1.2.3.4");
        assertThat(meta.userAgent()).isEqualTo("JUnit");
        assertThat(meta.deviceName()).isEqualTo("pc");
    }
}

