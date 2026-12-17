package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.Impl.ProjectServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectServiceImplTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private DeveloperRepository developerRepository;

    @Mock
    private SkillRepository skillRepository;

    @InjectMocks
    private ProjectServiceImpl projectService;

    private Developer owner;
    private Skill javaSkill;
    private Skill postgresSkill;
    private Project existingProject;

    @BeforeEach
    void setUp() {
        owner = new Developer();
        owner.setDeveloperId(1L);
        owner.setName("Alice");
        owner.setEmail("alice@example.com");

        javaSkill = new Skill("Java", "Backend");
        javaSkill.setId(1L);

        postgresSkill = new Skill("PostgreSQL", "Database");
        postgresSkill.setId(2L);

        existingProject = new Project();
        existingProject.setProjectId(100L);
        existingProject.setProjectTitle("DevConnect");
        existingProject.setDescription("Developer collaboration platform");
        existingProject.setOwner(owner);
        existingProject.setGithubUrl("https://github.com/alice/devconnect");
        existingProject.setTechStack(new ArrayList<>(List.of(javaSkill)));
    }

    @Test
    void createProject_resolvesOwnerAndSkills() {
        CreateProjectRequestDTO req = new CreateProjectRequestDTO();
        req.setProjectTitle("DevConnect");
        req.setDescription("Developer collaboration platform");
        req.setOwnerId(1L);
        req.setGithubUrl("https://github.com/alice/devconnect");
        req.setTechStackSkillIds(List.of(1L, 2L));

        when(developerRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperId("DevConnect", 1L))
                .thenReturn(false);
        when(skillRepository.findAllById(any())).thenReturn(List.of(javaSkill, postgresSkill));
        when(projectRepository.save(any(Project.class))).thenAnswer(inv -> {
            Project saved = inv.getArgument(0);
            saved.setProjectId(100L);
            return saved;
        });

        ProjectResponseDTO response = projectService.createProject(req);

        assertEquals(100L, response.getId());
        assertEquals("DevConnect", response.getProjectTitle());
        assertEquals(1L, response.getOwner().getId());
        assertEquals(List.of("Java", "PostgreSQL"), response.getTechStack());
    }

    @Test
    void createProject_duplicateTitleForSameOwner_throwsConflict() {
        CreateProjectRequestDTO req = new CreateProjectRequestDTO();
        req.setProjectTitle("DevConnect");
        req.setDescription("Duplicate");
        req.setOwnerId(1L);

        when(developerRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperId("DevConnect", 1L))
                .thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> projectService.createProject(req));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    void replaceProject_updatesAllFields() {
        UpdateProjectRequestDTO req = new UpdateProjectRequestDTO();
        req.setProjectTitle("DevConnect v2");
        req.setDescription("Updated description");
        req.setOwnerId(1L);
        req.setGithubUrl(null);
        req.setTechStackSkillIds(List.of(2L));

        when(projectRepository.findById(100L)).thenReturn(Optional.of(existingProject));
        when(developerRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot(
                "DevConnect v2", 1L, 100L)).thenReturn(false);
        when(skillRepository.findAllById(any())).thenReturn(List.of(postgresSkill));
        when(projectRepository.save(any(Project.class))).thenAnswer(inv -> inv.getArgument(0));

        ProjectResponseDTO response = projectService.replaceProject(100L, req);

        assertEquals(100L, response.getId());
        assertEquals("DevConnect v2", response.getProjectTitle());
        assertNull(response.getGithubUrl());
        assertEquals(List.of("PostgreSQL"), response.getTechStack());
    }

    @Test
    void updateProject_patchLeavesOmittedFieldsUnchanged() {
        PatchProjectRequestDTO patch = new PatchProjectRequestDTO();
        patch.setDescription("Patched description");
        patch.setGithubUrl(null); // clear optional field

        when(projectRepository.findById(100L)).thenReturn(Optional.of(existingProject));
        when(projectRepository.save(any(Project.class))).thenAnswer(inv -> inv.getArgument(0));

        ProjectResponseDTO response = projectService.updateProject(100L, patch);

        assertEquals("DevConnect", response.getProjectTitle()); // unchanged
        assertEquals("Patched description", response.getDescription()); // updated
        assertNull(response.getGithubUrl()); // cleared
        assertEquals(List.of("Java"), response.getTechStack()); // unchanged
    }

    @Test
    void getProjectsByDeveloperId_unknownDeveloper_throwsNotFound() {
        when(developerRepository.existsById(999L)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> projectService.getProjectsByDeveloperId(999L));
    }

    @Test
    void getProjectsBySkills_searchesMatchingAndNonmatching() {
        when(projectRepository.findProjectsBySkill("java")).thenReturn(List.of(existingProject));
        when(projectRepository.findProjectsBySkill("go")).thenReturn(List.of());

        assertEquals(1, projectService.getProjectsBySkills(List.of("Java")).size());
        assertTrue(projectService.getProjectsBySkills(List.of("Go")).isEmpty());
    }
}
