package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Shared validation and lookup helpers used by service implementations.
 */
final class ServiceHelper {

    private ServiceHelper() {}

    static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " is required and must not be blank"
            );
        }
        return value.trim();
    }

    static List<Skill> resolveSkills(List<Long> skillIds, SkillRepository skillRepository) {
        if (skillIds == null || skillIds.isEmpty()) {
            return new ArrayList<>();
        }

        Set<Long> uniqueIds = new LinkedHashSet<>();
        for (Long skillId : skillIds) {
            if (skillId == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Skill IDs must not contain null values"
                );
            }
            uniqueIds.add(skillId);
        }

        List<Skill> foundSkills = skillRepository.findAllById(uniqueIds);
        if (foundSkills.size() != uniqueIds.size()) {
            Set<Long> foundIds = foundSkills.stream()
                    .map(Skill::getId)
                    .collect(Collectors.toSet());
            List<Long> missingIds = uniqueIds.stream()
                    .filter(id -> !foundIds.contains(id))
                    .toList();
            throw new ResourceNotFoundException("Skill", "id", missingIds);
        }

        return new ArrayList<>(foundSkills);
    }

    static List<String> normalizeSkillNames(List<String> skills) {
        if (skills == null || skills.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "At least one skill parameter must be provided"
            );
        }

        List<String> normalized = skills.stream()
                .filter(s -> s != null && !s.isBlank())
                .map(s -> s.trim().toLowerCase())
                .distinct()
                .toList();

        if (normalized.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "At least one non-blank skill name must be provided"
            );
        }
        return normalized;
    }
}
