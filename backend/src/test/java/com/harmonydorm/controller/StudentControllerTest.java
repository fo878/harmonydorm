package com.harmonydorm.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.harmonydorm.dto.CreateStudentRequest;
import com.harmonydorm.entity.Student;
import com.harmonydorm.service.StudentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentController.class)
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StudentService studentService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void shouldGetStudentsSuccessfully() throws Exception {
        // Given
        List<Student> students = new ArrayList<>();
        when(studentService.getStudents(any())).thenReturn(org.springframework.data.domain.Page.empty());

        // When & Then
        mockMvc.perform(get("/students")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void shouldCreateStudentSuccessfully() throws Exception {
        // Given
        CreateStudentRequest request = new CreateStudentRequest();
        request.setStudentId("2024001");
        request.setName("张三");
        request.setClass_("高一1班");
        request.setRole("STUDENT");

        Student student = new Student();
        student.setStudentId("2024001");
        student.setName("张三");

        when(studentService.createStudent(any())).thenReturn(student);

        // When & Then
        mockMvc.perform(post("/students")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.studentId").value("2024001"));
    }

    @Test
    void shouldReturn401WhenNotAuthenticated() throws Exception {
        // When & Then
        mockMvc.perform(get("/students"))
                .andExpect(status().isUnauthorized());
    }
}
