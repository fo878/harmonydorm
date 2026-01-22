package com.harmonydorm.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.harmonydorm.dto.CreateRecordRequest;
import com.harmonydorm.entity.DeductionRecord;
import com.harmonydorm.service.DeductionRecordService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DeductionRecordController.class)
class DeductionRecordControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DeductionRecordService recordService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void shouldCreateRecordSuccessfully() throws Exception {
        // Given
        CreateRecordRequest request = new CreateRecordRequest();
        request.setStudentId("2024001");
        request.setRuleId(1);
        request.setDeductionDate(LocalDate.now());
        request.setPoints(2);
        request.setRemarks("测试备注");

        DeductionRecord record = new DeductionRecord();
        record.setRecordId(1);
        record.setStudentId("2024001");
        record.setPoints(2);

        when(recordService.createRecord(any(), any())).thenReturn(record);

        // When & Then
        mockMvc.perform(post("/records")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.recordId").value(1));
    }

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    void shouldGetTodayStatisticsSuccessfully() throws Exception {
        // When & Then
        mockMvc.perform(get("/records/today"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void shouldReturn401WhenNotAuthenticated() throws Exception {
        // When & Then
        mockMvc.perform(get("/records/today"))
                .andExpect(status().isUnauthorized());
    }
}
