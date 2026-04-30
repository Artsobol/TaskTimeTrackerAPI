package io.github.artsobol.tasktimetrackerapi.feature.auth.auth.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.artsobol.tasktimetrackerapi.feature.auth.auth.dto.request.RefreshTokenRequest;
import io.github.artsobol.tasktimetrackerapi.feature.auth.auth.service.RefreshService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("LogoutController tests")
class LogoutControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private RefreshService refreshService;

    @Test
    @DisplayName("POST /auth/logout returns 204 and deletes cookie")
    void logout_shouldReturn204_andDeleteCookie() throws Exception {
        RefreshTokenRequest body = new RefreshTokenRequest("rt");
        doNothing().when(refreshService).logout("rt");

        mockMvc.perform(post("/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isNoContent())
                .andExpect(header().string(HttpHeaders.SET_COOKIE, org.hamcrest.Matchers.containsString("Max-Age=0")))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, org.hamcrest.Matchers.containsString("refresh_token=")));

        verify(refreshService).logout("rt");
    }

    @Test
    @DisplayName("POST /auth/logout uses cookie token when body missing")
    void logout_shouldUseCookie_whenBodyMissing() throws Exception {
        doNothing().when(refreshService).logout("rt-cookie");

        mockMvc.perform(post("/auth/logout")
                        .cookie(new jakarta.servlet.http.Cookie("refresh_token", "rt-cookie")))
                .andExpect(status().isNoContent());

        verify(refreshService).logout("rt-cookie");
    }
}

