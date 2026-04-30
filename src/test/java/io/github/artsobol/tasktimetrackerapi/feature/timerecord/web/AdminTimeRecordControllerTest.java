package io.github.artsobol.tasktimetrackerapi.feature.timerecord.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.artsobol.tasktimetrackerapi.feature.timerecord.dto.request.CreateTimeRecordRequest;
import io.github.artsobol.tasktimetrackerapi.feature.timerecord.dto.response.TimeRecordResponse;
import io.github.artsobol.tasktimetrackerapi.feature.timerecord.service.TimeRecordService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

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
@DisplayName("AdminTimeRecordController tests")
class AdminTimeRecordControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private TimeRecordService timeRecordService;

    @Test
    @WithMockUser(authorities = "ADMIN")
    @DisplayName("GET /admin/time-records/{id} returns 200 for ADMIN")
    void getById_shouldReturn200_forAdmin() throws Exception {
        Instant start = Instant.parse("2026-04-29T10:00:00Z");
        Instant end = Instant.parse("2026-04-29T11:00:00Z");
        TimeRecordResponse response = new TimeRecordResponse(1L, null, null, "d", start, end, null);
        when(timeRecordService.getById(1L)).thenReturn(response);

        mockMvc.perform(get("/admin/time-records/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        verify(timeRecordService).getById(1L);
    }

    @Test
    @WithMockUser(authorities = "USER")
    @DisplayName("GET /admin/time-records/{id} returns 403 for non-admin")
    void getById_shouldReturn403_forNonAdmin() throws Exception {
        mockMvc.perform(get("/admin/time-records/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    @DisplayName("POST /admin/time-records/users/{userId}/tasks/{taskId} returns 201")
    void create_shouldReturn201_forAdmin() throws Exception {
        long userId = 10L;
        long taskId = 20L;

        Instant start = Instant.parse("2026-04-29T10:00:00Z");
        Instant end = Instant.parse("2026-04-29T11:00:00Z");

        CreateTimeRecordRequest request = new CreateTimeRecordRequest(start, end, "desc");
        TimeRecordResponse response = new TimeRecordResponse(1L, null, null, "desc", start, end, null);
        when(timeRecordService.create(eq(userId), eq(taskId), eq(request))).thenReturn(response);

        mockMvc.perform(post("/admin/time-records/users/{userId}/tasks/{taskId}", userId, taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, "http://localhost/admin/time-records/users/10/tasks/20/1"))
                .andExpect(jsonPath("$.id").value(1));

        verify(timeRecordService).create(userId, taskId, request);
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    @DisplayName("GET /admin/time-records/users/{userId} returns 200 list")
    void getByUserIdAndDateRange_shouldReturn200() throws Exception {
        long userId = 10L;
        LocalDate startDate = LocalDate.parse("2026-04-01");
        LocalDate endDate = LocalDate.parse("2026-04-30");

        when(timeRecordService.getByUserIdAndDateRange(userId, startDate, endDate))
                .thenReturn(List.of());

        mockMvc.perform(get("/admin/time-records/users/{userId}", userId)
                        .param("startDate", "2026-04-01")
                        .param("endDate", "2026-04-30"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));

        verify(timeRecordService).getByUserIdAndDateRange(userId, startDate, endDate);
    }
}

