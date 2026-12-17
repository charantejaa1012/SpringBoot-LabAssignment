package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.service.DeveloperService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DeveloperController.class)
class DeveloperControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DeveloperService developerService;

    private DeveloperResponseDTO sampleResponse() {
        DeveloperResponseDTO dto = new DeveloperResponseDTO();
        dto.setId(1L);
        dto.setName("Alice");
        dto.setEmail("alice@example.com");
        dto.setBio("Backend engineer");
        dto.setYearsOfExperience(3.0);
        dto.setGithubUrl("https://github.com/alice");
        dto.setLinkedinUrl("https://linkedin.com/in/alice");
        dto.setSkills(List.of("Java", "Spring Boot"));
        dto.setActiveProjectCount(1);
        return dto;
    }

    @Test
    void createDeveloper_returns201CreatedWithDto() throws Exception {
        when(developerService.createDeveloper(any())).thenReturn(sampleResponse());

        String body = """
                {
                  "name": "Alice",
                  "email": "alice@example.com",
                  "phoneNumber": "+919876543210",
                  "bio": "Backend engineer",
                  "githubUrl": "https://github.com/alice",
                  "linkedInUrl": "https://linkedin.com/in/alice",
                  "yearsOfExperience": 3.0,
                  "skillIds": [1, 2]
                }
                """;

        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Alice"))
                .andExpect(jsonPath("$.skills[0]").value("Java"));
    }

    @Test
    void getAllDevelopers_andGetById_andNotFound() throws Exception {
        when(developerService.getAllDevelopers()).thenReturn(List.of(sampleResponse()));
        when(developerService.getDeveloperById(1L)).thenReturn(sampleResponse());
        when(developerService.getDeveloperById(999L))
                .thenThrow(new ResourceNotFoundException("Developer", "id", 999L));

        mockMvc.perform(get("/api/v1/developers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));

        mockMvc.perform(get("/api/v1/developers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("alice@example.com"));

        mockMvc.perform(get("/api/v1/developers/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void patchDeveloper_distinguishesOmittedFromExplicitNull() throws Exception {
        when(developerService.updateDeveloper(eq(1L), any(PatchDeveloperRequestDTO.class)))
                .thenReturn(sampleResponse());

        String patchJson = """
                {
                  "bio": "New bio",
                  "githubUrl": null
                }
                """;

        mockMvc.perform(patch("/api/v1/developers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchJson))
                .andExpect(status().isOk());

        ArgumentCaptor<PatchDeveloperRequestDTO> captor = ArgumentCaptor.forClass(PatchDeveloperRequestDTO.class);
        verify(developerService).updateDeveloper(eq(1L), captor.capture());
        PatchDeveloperRequestDTO captured = captor.getValue();

        assertFalse(captured.isNameProvided());
        assertFalse(captured.isEmailProvided());
        assertTrue(captured.isBioProvided());
        assertEquals("New bio", captured.getBio());
        assertTrue(captured.isGithubUrlProvided());
        assertNull(captured.getGithubUrl());
    }

    @Test
    void searchDevelopers_andConflictStatus() throws Exception {
        when(developerService.getDevelopersBySkills(List.of("Java"))).thenReturn(List.of(sampleResponse()));
        when(developerService.createDeveloper(any()))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "Duplicate"));

        mockMvc.perform(get("/api/v1/developers/search").param("skill", "Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Alice"));

        String body = """
                {
                  "name": "Alice",
                  "email": "alice@example.com",
                  "phoneNumber": "+919876543210",
                  "bio": "Backend engineer",
                  "yearsOfExperience": 3.0
                }
                """;
        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict());
    }
}
