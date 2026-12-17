package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            SkillRepository skillRepository
    ) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll()
                .stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));

        return DeveloperResponseDTO.from(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkills(List<String> skills) {
        List<String> normalized = ServiceHelper.normalizeSkillNames(skills);
        List<Developer> developers = normalized.size() == 1
                ? developerRepository.getDeveloperBySkill(normalized.get(0))
                : developerRepository.findBySkillNames(normalized);

        return developers.stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO dto) {
        String name = ServiceHelper.requireNonBlank(dto.getName(), "name");
        String email = ServiceHelper.requireNonBlank(dto.getEmail(), "email");
        String phoneNumber = ServiceHelper.requireNonBlank(dto.getPhoneNumber(), "phoneNumber");
        String bio = ServiceHelper.requireNonBlank(dto.getBio(), "bio");
        Double yearsOfExperience = validateYearsOfExperience(dto.getYearsOfExperience(), true);

        if (developerRepository.existsByEmailOrPhoneNumber(email, phoneNumber)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Developer with this email or phone number already exists"
            );
        }

        List<Skill> skills = ServiceHelper.resolveSkills(dto.getSkillIds(), skillRepository);

        Developer newDeveloper = new Developer();
        newDeveloper.setName(name);
        newDeveloper.setEmail(email);
        newDeveloper.setPhoneNumber(phoneNumber);
        newDeveloper.setBio(bio);
        newDeveloper.setLinkedInURL(trimNullable(dto.getLinkedInUrl()));
        newDeveloper.setGitHubURL(trimNullable(dto.getGithubUrl()));
        newDeveloper.setYearsOfExperience(yearsOfExperience);
        newDeveloper.setSkills(skills);

        Developer savedDeveloper = developerRepository.save(newDeveloper);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO dto) {
        Developer existing = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));

        String name = ServiceHelper.requireNonBlank(dto.getName(), "name");
        String email = ServiceHelper.requireNonBlank(dto.getEmail(), "email");
        String phoneNumber = ServiceHelper.requireNonBlank(dto.getPhoneNumber(), "phoneNumber");
        String bio = ServiceHelper.requireNonBlank(dto.getBio(), "bio");
        Double yearsOfExperience = validateYearsOfExperience(dto.getYearsOfExperience(), true);

        checkUniqueEmailAndPhoneForUpdate(email, phoneNumber, developerId);

        List<Skill> skills = ServiceHelper.resolveSkills(dto.getSkillIds(), skillRepository);

        existing.setName(name);
        existing.setEmail(email);
        existing.setPhoneNumber(phoneNumber);
        existing.setBio(bio);
        existing.setGitHubURL(trimNullable(dto.getGithubUrl()));
        existing.setLinkedInURL(trimNullable(dto.getLinkedInUrl()));
        existing.setYearsOfExperience(yearsOfExperience);
        existing.setSkills(skills);

        Developer savedDeveloper = developerRepository.save(existing);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO dto) {
        Developer existing = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));

        if (dto.isNameProvided()) {
            existing.setName(ServiceHelper.requireNonBlank(dto.getName(), "name"));
        }

        if (dto.isEmailProvided()) {
            String email = ServiceHelper.requireNonBlank(dto.getEmail(), "email");
            if (developerRepository.existsByEmailAndDeveloperIdNot(email, developerId)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Another developer already uses email: " + email
                );
            }
            existing.setEmail(email);
        }

        if (dto.isPhoneNumberProvided()) {
            String phoneNumber = ServiceHelper.requireNonBlank(dto.getPhoneNumber(), "phoneNumber");
            if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Another developer already uses phone number: " + phoneNumber
                );
            }
            existing.setPhoneNumber(phoneNumber);
        }

        if (dto.isBioProvided()) {
            existing.setBio(ServiceHelper.requireNonBlank(dto.getBio(), "bio"));
        }

        if (dto.isGithubUrlProvided()) {
            existing.setGitHubURL(trimNullable(dto.getGithubUrl()));
        }

        if (dto.isLinkedInUrlProvided()) {
            existing.setLinkedInURL(trimNullable(dto.getLinkedInUrl()));
        }

        if (dto.isYearsOfExperienceProvided()) {
            existing.setYearsOfExperience(validateYearsOfExperience(dto.getYearsOfExperience(), false));
        }

        if (dto.isSkillIdsProvided()) {
            List<Skill> skills = ServiceHelper.resolveSkills(dto.getSkillIds(), skillRepository);
            existing.setSkills(skills);
        }

        Developer savedDeveloper = developerRepository.save(existing);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    private void checkUniqueEmailAndPhoneForUpdate(String email, String phoneNumber, Long developerId) {
        if (developerRepository.existsByEmailAndDeveloperIdNot(email, developerId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Another developer already uses email: " + email
            );
        }
        if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Another developer already uses phone number: " + phoneNumber
            );
        }
    }

    private Double validateYearsOfExperience(Double years, boolean required) {
        if (years == null) {
            if (required) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "yearsOfExperience is required"
                );
            }
            return null;
        }
        if (years < 0 || years > 60) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "yearsOfExperience must be between 0 and 60"
            );
        }
        return years;
    }

    private String trimNullable(String value) {
        return value == null ? null : value.trim();
    }
}
