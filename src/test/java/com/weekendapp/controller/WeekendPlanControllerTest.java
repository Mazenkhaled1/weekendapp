package com.weekendapp.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.weekendapp.config.PodInfo;
import com.weekendapp.dto.WeekendPlanRequest;
import com.weekendapp.exception.ResourceNotFoundException;
import com.weekendapp.model.WeekendPlan;
import com.weekendapp.service.WeekendPlanService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(WeekendPlanController.class)
@Import(PodInfo.class)
@TestPropertySource(properties = "POD_NAME=test-pod")
class WeekendPlanControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private WeekendPlanService service;

    private WeekendPlan plan(Long id) {
        return new WeekendPlan(id, "Hiking", "Morning hike", "Mountains", LocalDate.of(2026, 12, 26));
    }

    private String body(String title) throws Exception {
        return objectMapper.writeValueAsString(
                new WeekendPlanRequest(title, "Morning hike", "Mountains", LocalDate.of(2026, 12, 26)));
    }

    @Test
    void getAllReturnsPlansWithPodId() throws Exception {
        when(service.findAll()).thenReturn(List.of(plan(1L), plan(2L)));

        mockMvc.perform(get("/api/plans"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Pod-Id", "test-pod"))
                .andExpect(jsonPath("$.podId").value("test-pod"))
                .andExpect(jsonPath("$.data.length()").value(2));
    }

    @Test
    void getByIdReturnsPlan() throws Exception {
        when(service.findById(1L)).thenReturn(plan(1L));

        mockMvc.perform(get("/api/plans/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.podId").value("test-pod"))
                .andExpect(jsonPath("$.data.title").value("Hiking"))
                .andExpect(jsonPath("$.data.planDate").value("2026-12-26"));
    }

    @Test
    void getByIdReturns404WhenMissing() throws Exception {
        when(service.findById(99L)).thenThrow(new ResourceNotFoundException(99L));

        mockMvc.perform(get("/api/plans/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.podId").value("test-pod"))
                .andExpect(jsonPath("$.message").value("Weekend plan with id 99 not found"));
    }

    @Test
    void postCreatesPlan() throws Exception {
        when(service.create(any(WeekendPlanRequest.class))).thenReturn(plan(1L));

        mockMvc.perform(post("/api/plans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("Hiking")))
                .andExpect(status().isCreated())
                .andExpect(header().string("X-Pod-Id", "test-pod"))
                .andExpect(jsonPath("$.podId").value("test-pod"))
                .andExpect(jsonPath("$.data.id").value(1));
    }

    @Test
    void postWithBlankTitleReturns400() throws Exception {
        mockMvc.perform(post("/api/plans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.podId").value("test-pod"))
                .andExpect(jsonPath("$.errors.title").exists());
    }

    @Test
    void putUpdatesPlan() throws Exception {
        WeekendPlan updated = plan(1L);
        updated.setTitle("Beach");
        when(service.update(eq(1L), any(WeekendPlanRequest.class))).thenReturn(updated);

        mockMvc.perform(put("/api/plans/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("Beach")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.podId").value("test-pod"))
                .andExpect(jsonPath("$.data.title").value("Beach"));
    }

    @Test
    void deleteRemovesPlan() throws Exception {
        mockMvc.perform(delete("/api/plans/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.podId").value("test-pod"))
                .andExpect(jsonPath("$.data").value("Weekend plan 1 deleted"));

        verify(service).delete(1L);
    }

    @Test
    void deleteReturns404WhenMissing() throws Exception {
        doThrow(new ResourceNotFoundException(99L)).when(service).delete(99L);

        mockMvc.perform(delete("/api/plans/99"))
                .andExpect(status().isNotFound());
    }
}
