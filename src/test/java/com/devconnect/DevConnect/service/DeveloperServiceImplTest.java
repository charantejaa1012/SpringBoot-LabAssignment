package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.Impl.DeveloperServiceImpl;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeveloperServiceImplTest {

    @Mock
    private DeveloperRepository developerRepository;

    @Mock
    private SkillRepository skillRepository;

    @InjectMocks
    private DeveloperServiceImpl developerService;

    private Skill javaSkill;
    private Skill springSkill;
    private Developer existingDeveloper;

    @BeforeEach
    void setUp() {
        javaSkill = new Skill("Java", "Backend");
        javaSkill.setId(1L);

        springSkill = new Skill("Spring Boot", "Backend");
        springSkill.setId(2L);

        existingDeveloper = new Developer();
        existingDeveloper.setDeveloperId(10L);
        existingDeveloper.setName("Alice");
        existingDeveloper.setEmail("alice@example.com");
        existingDeveloper.setPhoneNumber("+919876543210");
        existingDeveloper.setBio("Backend engineer");
        existingDeveloper.setGitHubURL("https://github.com/alice");
        existingDeveloper.setLinkedInURL("https://linkedin.com/in/alice");
        existingDeveloper.setYearsOfExperience(3.5);
        existingDeveloper.setSkills(new ArrayList<>(List.of(javaSkill)));
    }

    @Test
    void createDeveloper_resolvesSkillsAndReturnsDto() {
        CreateDeveloperRequestDTO req = new CreateDeveloperRequestDTO();
        req.setName("Alice");
        req.setEmail("alice@example.com");
        req.setPhoneNumber("+919876543210");
        req.setBio("Backend engineer");
        req.setGithubUrl("https://github.com/alice");
        req.setLinkedInUrl("https://linkedin.com/in/alice");
        req.setYearsOfExperience(3.5);
        req.setSkillIds(List.of(1L, 2L));

        when(developerRepository.existsByEmailOrPhoneNumber("alice@example.com", "+919876543210"))
                .thenReturn(false);
        when(skillRepository.findAllById(any())).thenReturn(List.of(javaSkill, springSkill));
        when(developerRepository.save(any(Developer.class))).thenAnswer(inv -> {
            Developer saved = inv.getArgument(0);
            saved.setDeveloperId(10L);
            return saved;
        });

        DeveloperResponseDTO response = developerService.createDeveloper(req);

        assertEquals(10L, response.getId());
        assertEquals("Alice", response.getName());
        assertEquals(3.5, response.getYearsOfExperience());
        assertEquals(List.of("Java", "Spring Boot"), response.getSkills());
        assertEquals(0, response.getActiveProjectCount());
    }

    @Test
    void createDeveloper_duplicateEmailOrPhone_throwsConflict() {
        CreateDeveloperRequestDTO req = new CreateDeveloperRequestDTO();
        req.setName("Alice");
        req.setEmail("alice@example.com");
        req.setPhoneNumber("+919876543210");
        req.setBio("Bio");
        req.setYearsOfExperience(2.0);

        when(developerRepository.existsByEmailOrPhoneNumber("alice@example.com", "+919876543210"))
                .thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> developerService.createDeveloper(req));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    void getDeveloperById_unknownId_throwsNotFound() {
        when(developerRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> developerService.getDeveloperById(999L));
    }

    @Test
    void replaceDeveloper_updatesAllPermittedFieldsAndPreservesId() {
        UpdateDeveloperRequestDTO req = new UpdateDeveloperRequestDTO();
        req.setName("Alice Updated");
        req.setEmail("alice.new@example.com");
        req.setPhoneNumber("+919876543211");
        req.setBio("Senior backend engineer");
        req.setGithubUrl(null);
        req.setLinkedInUrl("https://linkedin.com/in/alice-new");
        req.setYearsOfExperience(5.0);
        req.setSkillIds(List.of(2L));

        when(developerRepository.findById(10L)).thenReturn(Optional.of(existingDeveloper));
        when(developerRepository.existsByEmailAndDeveloperIdNot("alice.new@example.com", 10L))
                .thenReturn(false);
        when(developerRepository.existsByPhoneNumberAndDeveloperIdNot("+919876543211", 10L))
                .thenReturn(false);
        when(skillRepository.findAllById(any())).thenReturn(List.of(springSkill));
        when(developerRepository.save(any(Developer.class))).thenAnswer(inv -> inv.getArgument(0));

        DeveloperResponseDTO response = developerService.replaceDeveloper(10L, req);

        assertEquals(10L, response.getId());
        assertEquals("Alice Updated", response.getName());
        assertNull(response.getGithubUrl());
        assertEquals(5.0, response.getYearsOfExperience());
        assertEquals(List.of("Spring Boot"), response.getSkills());
    }

    @Test
    void updateDeveloper_patchLeavesOmittedFieldsUnchangedAndClearsExplicitNullNullableFields() {
        PatchDeveloperRequestDTO patch = new PatchDeveloperRequestDTO();
        patch.setBio("Updated bio only");
        patch.setGithubUrl(null); // explicit null -> should clear githubUrl

        when(developerRepository.findById(10L)).thenReturn(Optional.of(existingDeveloper));
        when(developerRepository.save(any(Developer.class))).thenAnswer(inv -> inv.getArgument(0));

        DeveloperResponseDTO response = developerService.updateDeveloper(10L, patch);

        assertEquals("Alice", response.getName()); // omitted -> unchanged
        assertEquals("alice@example.com", response.getEmail()); // omitted -> unchanged
        assertEquals("Updated bio only", response.getBio()); // updated
        assertNull(response.getGithubUrl()); // explicitly cleared
        assertEquals("https://linkedin.com/in/alice", response.getLinkedinUrl()); // omitted -> unchanged
        assertEquals(List.of("Java"), response.getSkills()); // omitted -> unchanged
    }

    @Test
    void updateDeveloper_patchExplicitNullOnRequiredField_throwsBadRequest() {
        PatchDeveloperRequestDTO patch = new PatchDeveloperRequestDTO();
        patch.setName(null);

        when(developerRepository.findById(10L)).thenReturn(Optional.of(existingDeveloper));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> developerService.updateDeveloper(10L, patch));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void getDevelopersBySkills_searchesMatchingAndNonmatching() {
        when(developerRepository.getDeveloperBySkill("java")).thenReturn(List.of(existingDeveloper));
        when(developerRepository.getDeveloperBySkill("rust")).thenReturn(List.of());

        List<DeveloperResponseDTO> matched = developerService.getDevelopersBySkills(List.of("Java"));
        List<DeveloperResponseDTO> unmatched = developerService.getDevelopersBySkills(List.of("Rust"));

        assertEquals(1, matched.size());
        assertEquals("Alice", matched.get(0).getName());
        assertTrue(unmatched.isEmpty());
    }
}
