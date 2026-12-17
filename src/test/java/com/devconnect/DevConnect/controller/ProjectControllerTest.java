package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectOwnerDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.service.ProjectService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProjectController.class)
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectService projectService;

    private ProjectResponseDTO sampleProject() {
        ProjectResponseDTO dto = new ProjectResponseDTO();
        dto.setId(100L);
        dto.setProjectTitle("DevConnect");
        dto.setDescription("Collaboration hub");
        dto.setGithubUrl("https://github.com/alice/devconnect");
        dto.setOwner(new ProjectOwnerDTO(1L, "Alice", "alice@example.com"));
        dto.setTechStack(List.of("Java", "PostgreSQL"));
        return dto;
    }

    @Test
    void createAndRetrieveProjects() throws Exception {
        when(projectService.createProject(any())).thenReturn(sampleProject());
        when(projectService.getAllProjects()).thenReturn(List.of(sampleProject()));
        when(projectService.getProjectById(100L)).thenReturn(sampleProject());
        when(projectService.getProjectById(999L))
                .thenThrow(new ResourceNotFoundException("Project", "id", 999L));

        String body = """
                {
                  "projectTitle": "DevConnect",
                  "description": "Collaboration hub",
                  "ownerId": 1,
                  "techStackSkillIds": [1, 2],
                  "githubUrl": "https://github.com/alice/devconnect"
                }
                """;

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(100))
                .andExpect(jsonPath("$.owner.id").value(1));

        mockMvc.perform(get("/api/v1/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].projectTitle").value("DevConnect"));

        mockMvc.perform(get("/api/v1/projects/100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.techStack[0]").value("Java"));

        mockMvc.perform(get("/api/v1/projects/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void putPatchSearchAndProjectsByDeveloper() throws Exception {
        when(projectService.replaceProject(eq(100L), any())).thenReturn(sampleProject());
        when(projectService.updateProject(eq(100L), any(PatchProjectRequestDTO.class)))
                .thenReturn(sampleProject());
        when(projectService.getProjectsBySkills(List.of("Java", "PostgreSQL")))
                .thenReturn(List.of(sampleProject()));
        when(projectService.getProjectsByDeveloperId(1L)).thenReturn(List.of(sampleProject()));

        String putBody = """
                {
                  "projectTitle": "DevConnect",
                  "description": "Collaboration hub",
                  "ownerId": 1,
                  "techStackSkillIds": [1, 2],
                  "githubUrl": "https://github.com/alice/devconnect"
                }
                """;

        mockMvc.perform(put("/api/v1/projects/100")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(putBody))
                .andExpect(status().isOk());

        String patchBody = """
                {
                  "description": "Updated only description",
                  "githubUrl": null
                }
                """;

        mockMvc.perform(patch("/api/v1/projects/100")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchBody))
                .andExpect(status().isOk());

        ArgumentCaptor<PatchProjectRequestDTO> captor = ArgumentCaptor.forClass(PatchProjectRequestDTO.class);
        verify(projectService).updateProject(eq(100L), captor.capture());
        PatchProjectRequestDTO captured = captor.getValue();
        assertFalse(captured.isProjectTitleProvided());
        assertTrue(captured.isDescriptionProvided());
        assertEquals("Updated only description", captured.getDescription());
        assertTrue(captured.isGithubUrlProvided());
        assertNull(captured.getGithubUrl());

        mockMvc.perform(get("/api/v1/projects/search").param("skills", "Java,PostgreSQL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(100));

        mockMvc.perform(get("/api/v1/projects/developers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].owner.name").value("Alice"));
    }
}
