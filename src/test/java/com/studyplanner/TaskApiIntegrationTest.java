package com.studyplanner;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.studyplanner.repo.TaskRepository;
import com.studyplanner.web.CreateTaskRequest;
import com.studyplanner.web.UpdateTaskRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Minimal integration tests for the Task API.
 *
 * Purpose:
 * - Prove endpoints work
 * - Supports portfolio evaluation (testing & correctness)
 */
@SpringBootTest(properties = {
        "spring.datasource.url=${TEST_DB_URL}",
        "spring.datasource.username=${TEST_DB_USER}",
        "spring.datasource.password=${TEST_DB_PASSWORD}"
})
@AutoConfigureMockMvc
class TaskApiIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired TaskRepository repository;

    @BeforeEach
    void resetStorage() {
        // Only use a dedicated disposable test database.
        repository.deleteAll();
    }

    @Test
    void create_then_list_tasks() throws Exception {
        CreateTaskRequest req = new CreateTaskRequest();
        req.setTitle("Test task");
        req.setDueDate("2030-01-01");
        req.setPriority("Medium");

        mvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", greaterThan(0)))
                .andExpect(jsonPath("$.title", is("Test task")))
                .andExpect(jsonPath("$.done", is(false)));

        mvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("Test task")));
    }

    @Test
    void update_task_done_flag() throws Exception {
        // Create first
        CreateTaskRequest create = new CreateTaskRequest();
        create.setTitle("Toggle done");
        create.setDueDate("2030-02-02");
        create.setPriority("Low");

        String createdJson = mvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(create)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        long id = mapper.readTree(createdJson).get("id").asLong();

        UpdateTaskRequest update = new UpdateTaskRequest();
        update.setTitle("Toggle done");
        update.setDueDate("2030-02-02");
        update.setPriority("Low");
        update.setDone(true);

        mvc.perform(put("/api/tasks/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(update)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.done", is(true)));

        mvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].done", is(true)));
    }

    @Test
    void delete_task() throws Exception {
        CreateTaskRequest create = new CreateTaskRequest();
        create.setTitle("Delete me");
        create.setDueDate("2030-03-03");
        create.setPriority("High");

        String createdJson = mvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(create)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        long id = mapper.readTree(createdJson).get("id").asLong();

        mvc.perform(delete("/api/tasks/" + id))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }
}
