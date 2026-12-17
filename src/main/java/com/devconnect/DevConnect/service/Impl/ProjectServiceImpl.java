package com.devconnect.DevConnect.service.Impl;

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
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillRepository skillRepository
    ) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll()
                .stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
        return ProjectResponseDTO.from(project);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkills(List<String> skills) {
        List<String> normalized = ServiceHelper.normalizeSkillNames(skills);
        List<Project> projects = normalized.size() == 1
                ? projectRepository.findProjectsBySkill(normalized.get(0))
                : projectRepository.findProjectsBySkillNames(normalized);

        return projects.stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer", "id", developerId);
        }

        return projectRepository.findProjectsByDeveloperId(developerId)
                .stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO dto) {
        String title = ServiceHelper.requireNonBlank(dto.getProjectTitle(), "projectTitle");
        String description = ServiceHelper.requireNonBlank(dto.getDescription(), "description");
        Developer owner = resolveOwner(dto.getOwnerId());

        if (projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperId(title, owner.getDeveloperId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A project with title '" + title + "' already exists for this owner"
            );
        }

        List<Skill> techStack = ServiceHelper.resolveSkills(dto.getTechStackSkillIds(), skillRepository);

        Project project = new Project();
        project.setProjectTitle(title);
        project.setDescription(description);
        project.setOwner(owner);
        project.setGithubUrl(trimNullable(dto.getGithubUrl()));
        project.setTechStack(techStack);

        Project saved = projectRepository.save(project);
        return ProjectResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO dto) {
        Project existing = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));

        String title = ServiceHelper.requireNonBlank(dto.getProjectTitle(), "projectTitle");
        String description = ServiceHelper.requireNonBlank(dto.getDescription(), "description");
        Developer owner = resolveOwner(dto.getOwnerId());

        if (projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot(
                title, owner.getDeveloperId(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A project with title '" + title + "' already exists for this owner"
            );
        }

        List<Skill> techStack = ServiceHelper.resolveSkills(dto.getTechStackSkillIds(), skillRepository);

        existing.setProjectTitle(title);
        existing.setDescription(description);
        existing.setOwner(owner);
        existing.setGithubUrl(trimNullable(dto.getGithubUrl()));
        existing.setTechStack(techStack);

        Project saved = projectRepository.save(existing);
        return ProjectResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO dto) {
        Project existing = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));

        boolean titleOrOwnerChanged = false;

        if (dto.isProjectTitleProvided()) {
            existing.setProjectTitle(ServiceHelper.requireNonBlank(dto.getProjectTitle(), "projectTitle"));
            titleOrOwnerChanged = true;
        }

        if (dto.isDescriptionProvided()) {
            existing.setDescription(ServiceHelper.requireNonBlank(dto.getDescription(), "description"));
        }

        if (dto.isOwnerIdProvided()) {
            existing.setOwner(resolveOwner(dto.getOwnerId()));
            titleOrOwnerChanged = true;
        }

        if (dto.isGithubUrlProvided()) {
            existing.setGithubUrl(trimNullable(dto.getGithubUrl()));
        }

        if (dto.isTechStackSkillIdsProvided()) {
            List<Skill> techStack = ServiceHelper.resolveSkills(dto.getTechStackSkillIds(), skillRepository);
            existing.setTechStack(techStack);
        }

        if (titleOrOwnerChanged && projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot(
                existing.getProjectTitle(), existing.getOwner().getDeveloperId(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A project with title '" + existing.getProjectTitle() + "' already exists for this owner"
            );
        }

        Project saved = projectRepository.save(existing);
        return ProjectResponseDTO.from(saved);
    }

    private Developer resolveOwner(Long ownerId) {
        if (ownerId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId is required");
        }
        return developerRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", ownerId));
    }

    private String trimNullable(String value) {
        return value == null ? null : value.trim();
    }
}
