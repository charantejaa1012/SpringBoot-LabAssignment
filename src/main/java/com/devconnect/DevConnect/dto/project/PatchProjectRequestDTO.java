package com.devconnect.DevConnect.dto.project;

import java.util.List;

/**
 * Request DTO for partial project updates (PATCH /api/v1/projects/{id}).
 * Tracks whether each field was explicitly included in the JSON payload so that
 * omitted fields remain unchanged while explicit null values are handled intentionally.
 */
public class PatchProjectRequestDTO {

    private String projectTitle;
    private boolean projectTitleProvided;

    private String description;
    private boolean descriptionProvided;

    private Long ownerId;
    private boolean ownerIdProvided;

    private List<Long> techStackSkillIds;
    private boolean techStackSkillIdsProvided;

    private String githubUrl;
    private boolean githubUrlProvided;

    public PatchProjectRequestDTO() {}

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
        this.projectTitleProvided = true;
    }

    public boolean isProjectTitleProvided() {
        return projectTitleProvided;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.descriptionProvided = true;
    }

    public boolean isDescriptionProvided() {
        return descriptionProvided;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.ownerIdProvided = true;
    }

    public boolean isOwnerIdProvided() {
        return ownerIdProvided;
    }

    public List<Long> getTechStackSkillIds() {
        return techStackSkillIds;
    }

    public void setTechStackSkillIds(List<Long> techStackSkillIds) {
        this.techStackSkillIds = techStackSkillIds;
        this.techStackSkillIdsProvided = true;
    }

    public boolean isTechStackSkillIdsProvided() {
        return techStackSkillIdsProvided;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
        this.githubUrlProvided = true;
    }

    public boolean isGithubUrlProvided() {
        return githubUrlProvided;
    }
}
