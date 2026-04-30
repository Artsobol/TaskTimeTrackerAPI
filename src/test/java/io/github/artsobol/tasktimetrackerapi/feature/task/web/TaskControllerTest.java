package io.github.artsobol.tasktimetrackerapi.feature.task.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.artsobol.tasktimetrackerapi.exception.http.NotFoundException;
import io.github.artsobol.tasktimetrackerapi.feature.task.dto.request.CreateTaskRequest;
import io.github.artsobol.tasktimetrackerapi.feature.task.dto.response.TaskResponse;
import io.github.artsobol.tasktimetrackerapi.feature.task.entity.TaskStatus;
import io.github.artsobol.tasktimetrackerapi.feature.task.service.TaskFinder;
import io.github.artsobol.tasktimetrackerapi.feature.task.service.TaskService;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("TaskController tests")
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private TaskService taskService;

    @MockitoBean
    private TaskFinder taskFinder;

    @Test
    @WithMockUser(authorities = "USER")
    @DisplayName("GET /tasks/{id} returns 200 with task")
    void getById_shouldReturn200() throws Exception {
        TaskResponse response = TaskResponse.builder()
                .id(1L)
                .title("T")
                .description("D")
                .status(TaskStatus.NEW)
                .createdAt(Instant.parse("2026-04-01T10:00:00Z"))
                .updatedAt(Instant.parse("2026-04-01T10:00:00Z"))
                .build();

        when(taskService.getById(1L)).thenReturn(response);

        mockMvc.perform(get("/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("T"));

        verify(taskService).getById(1L);
    }

    @Test
    @WithMockUser(authorities = "USER")
    @DisplayName("GET /tasks/{id} returns 404 when service throws NotFound")
    void getById_shouldReturn404() throws Exception {
        when(taskService.getById(999L)).thenThrow(new NotFoundException("task.not.found", 999L));

        mockMvc.perform(get("/tasks/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(404));

        verify(taskService).getById(999L);
    }

    @Test
    @WithMockUser(authorities = "USER")
    @DisplayName("GET /tasks/{id} returns 400 for non-positive id")
    void getById_shouldReturn400_whenInvalidId() throws Exception {
        mockMvc.perform(get("/tasks/0"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(authorities = "USER")
    @DisplayName("POST /tasks returns 201 and Location")
    void create_shouldReturn201() throws Exception {
        CreateTaskRequest request = new CreateTaskRequest("Title", "Desc");
        TaskResponse response = TaskResponse.builder().id(1L).title("Title").description("Desc").status(TaskStatus.NEW).build();

        when(taskService.create(any(CreateTaskRequest.class))).thenReturn(response);

        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, "http://localhost/tasks/1"))
                .andExpect(jsonPath("$.id").value(1));

        verify(taskService).create(eq(request));
    }

    @Test
    @WithMockUser(authorities = "USER")
    @DisplayName("POST /tasks returns 400 for invalid body")
    void create_shouldReturn400_whenInvalidBody() throws Exception {
        String invalidJson = "{\"title\":\"\",\"description\":\"x\"}";

        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(authorities = "USER")
    @DisplayName("PATCH /tasks/{id}/done returns 200")
    void changeToDone_shouldReturn200() throws Exception {
        TaskResponse response = TaskResponse.builder().id(1L).status(TaskStatus.DONE).title("T").build();
        when(taskService.changeToDone(1L)).thenReturn(response);

        mockMvc.perform(patch("/tasks/1/done"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DONE"));

        verify(taskService).changeToDone(1L);
    }
}

