package io.github.artsobol.tasktimetrackerapi.feature.timerecord.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.artsobol.tasktimetrackerapi.feature.timerecord.dto.request.CreateTimeRecordRequest;
import io.github.artsobol.tasktimetrackerapi.feature.timerecord.dto.response.TimeRecordResponse;
import io.github.artsobol.tasktimetrackerapi.feature.timerecord.service.TimeRecordService;
import io.github.artsobol.tasktimetrackerapi.security.user.UserPrincipal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("UserTimeRecordController tests")
class UserTimeRecordControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private TimeRecordService timeRecordService;

    private static RequestPostProcessor userAuth(long userId) {
        UserPrincipal principal = new UserPrincipal(userId, "user", List.of(new SimpleGrantedAuthority("USER")));
        var auth = new UsernamePasswordAuthenticationToken(principal, null, principal.authorities());
        return SecurityMockMvcRequestPostProcessors.authentication(auth);
    }

    @Test
    @DisplayName("POST /me/time-records/tasks/{taskId} returns 201")
    void create_shouldReturn201() throws Exception {
        long userId = 10L;
        long taskId = 20L;

        Instant start = Instant.parse("2026-04-29T10:00:00Z");
        Instant end = Instant.parse("2026-04-29T11:00:00Z");
        CreateTimeRecordRequest request = new CreateTimeRecordRequest(start, end, "desc");

        TimeRecordResponse response = new TimeRecordResponse(1L, null, null, "desc", start, end, Instant.parse("2026-04-29T11:05:00Z"));
        when(timeRecordService.create(eq(userId), eq(taskId), eq(request))).thenReturn(response);

        mockMvc.perform(post("/me/time-records/tasks/{taskId}", taskId)
                        .with(userAuth(userId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, "http://localhost/me/time-records/tasks/20/1"))
                .andExpect(jsonPath("$.id").value(1));

        verify(timeRecordService).create(userId, taskId, request);
    }

    @Test
    @DisplayName("POST /me/time-records/tasks/{taskId} returns 400 for invalid taskId")
    void create_shouldReturn400_whenTaskIdInvalid() throws Exception {
        Instant start = Instant.parse("2026-04-29T10:00:00Z");
        Instant end = Instant.parse("2026-04-29T11:00:00Z");
        CreateTimeRecordRequest request = new CreateTimeRecordRequest(start, end, "desc");

        mockMvc.perform(post("/me/time-records/tasks/{taskId}", 0)
                        .with(userAuth(10L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /me/time-records returns 200 with list")
    void getMyRecordsByDateRange_shouldReturn200() throws Exception {
        long userId = 10L;
        LocalDate startDate = LocalDate.parse("2026-04-01");
        LocalDate endDate = LocalDate.parse("2026-04-30");

        Instant start = Instant.parse("2026-04-10T10:00:00Z");
        Instant end = Instant.parse("2026-04-10T11:00:00Z");

        List<TimeRecordResponse> response = List.of(
                new TimeRecordResponse(1L, null, null, "d1", start, end, null)
        );

        when(timeRecordService.getByUserIdAndDateRange(userId, startDate, endDate)).thenReturn(response);

        mockMvc.perform(get("/me/time-records")
                        .with(userAuth(userId))
                        .param("startDate", "2026-04-01")
                        .param("endDate", "2026-04-30"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value(1));

        verify(timeRecordService).getByUserIdAndDateRange(userId, startDate, endDate);
    }
}

