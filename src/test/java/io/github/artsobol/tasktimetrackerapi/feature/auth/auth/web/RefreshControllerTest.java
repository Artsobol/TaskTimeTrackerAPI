package io.github.artsobol.tasktimetrackerapi.feature.auth.auth.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.artsobol.tasktimetrackerapi.feature.auth.auth.dto.request.RefreshTokenRequest;
import io.github.artsobol.tasktimetrackerapi.feature.auth.auth.dto.response.AuthResponse;
import io.github.artsobol.tasktimetrackerapi.feature.auth.auth.dto.response.UserInfo;
import io.github.artsobol.tasktimetrackerapi.feature.auth.auth.service.RefreshService;
import io.github.artsobol.tasktimetrackerapi.feature.auth.refreshtoken.dto.request.RotateRefreshTokenRequest;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("RefreshController tests")
class RefreshControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private RefreshService refreshService;

    @Test
    @DisplayName("POST /auth/refresh uses token from body")
    void refresh_shouldUseTokenFromBody() throws Exception {
        RefreshTokenRequest body = new RefreshTokenRequest("rt-old");
        AuthResponse response = new AuthResponse("at", "rt-new", new UserInfo(1L, "user", Role.USER));

        when(refreshService.refresh(org.mockito.ArgumentMatchers.any(RotateRefreshTokenRequest.class))).thenReturn(response);

        ArgumentCaptor<RotateRefreshTokenRequest> captor = ArgumentCaptor.forClass(RotateRefreshTokenRequest.class);

        mockMvc.perform(post("/auth/refresh")
                        .header(HttpHeaders.USER_AGENT, "JUnit")
                        .with(r -> {
                            r.setRemoteAddr("1.2.3.4");
                            return r;
                        })
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.SET_COOKIE, org.hamcrest.Matchers.containsString("refresh_token=rt-new")))
                .andExpect(jsonPath("$.refreshToken").value("rt-new"));

        verify(refreshService).refresh(captor.capture());
        RotateRefreshTokenRequest req = captor.getValue();
        assertThat(req.rawRefreshToken()).isEqualTo("rt-old");
        assertThat(req.ipAddress()).isEqualTo("1.2.3.4");
        assertThat(req.userAgent()).isEqualTo("JUnit");
    }

    @Test
    @DisplayName("POST /auth/refresh uses token from cookie when body missing")
    void refresh_shouldUseTokenFromCookie_whenBodyMissing() throws Exception {
        AuthResponse response = new AuthResponse("at", "rt-new", new UserInfo(1L, "user", Role.USER));
        when(refreshService.refresh(org.mockito.ArgumentMatchers.any(RotateRefreshTokenRequest.class))).thenReturn(response);

        ArgumentCaptor<RotateRefreshTokenRequest> captor = ArgumentCaptor.forClass(RotateRefreshTokenRequest.class);

        mockMvc.perform(post("/auth/refresh")
                        .cookie(new jakarta.servlet.http.Cookie("refresh_token", "rt-cookie"))
                        .header(HttpHeaders.USER_AGENT, "JUnit")
                        .with(r -> {
                            r.setRemoteAddr("9.9.9.9");
                            return r;
                        }))
                .andExpect(status().isCreated());

        verify(refreshService).refresh(captor.capture());
        RotateRefreshTokenRequest req = captor.getValue();
        assertThat(req.rawRefreshToken()).isEqualTo("rt-cookie");
        assertThat(req.ipAddress()).isEqualTo("9.9.9.9");
        assertThat(req.userAgent()).isEqualTo("JUnit");
    }
}

