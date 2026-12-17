package com.devconnect.DevConnect.dto.developer;

import java.util.List;

/**
 * Request DTO for partial developer updates (PATCH /api/v1/developers/{id}).
 * Tracks whether each field was explicitly included in the JSON payload so that
 * omitted fields remain unchanged while explicit null values are handled intentionally.
 */
public class PatchDeveloperRequestDTO {

    private String name;
    private boolean nameProvided;

    private String email;
    private boolean emailProvided;

    private String phoneNumber;
    private boolean phoneNumberProvided;

    private String bio;
    private boolean bioProvided;

    private String githubUrl;
    private boolean githubUrlProvided;

    private String linkedInUrl;
    private boolean linkedInUrlProvided;

    private Double yearsOfExperience;
    private boolean yearsOfExperienceProvided;

    private List<Long> skillIds;
    private boolean skillIdsProvided;

    public PatchDeveloperRequestDTO() {}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.nameProvided = true;
    }

    public boolean isNameProvided() {
        return nameProvided;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.emailProvided = true;
    }

    public boolean isEmailProvided() {
        return emailProvided;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        this.phoneNumberProvided = true;
    }

    public boolean isPhoneNumberProvided() {
        return phoneNumberProvided;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
        this.bioProvided = true;
    }

    public boolean isBioProvided() {
        return bioProvided;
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

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
        this.linkedInUrlProvided = true;
    }

    public boolean isLinkedInUrlProvided() {
        return linkedInUrlProvided;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
        this.yearsOfExperienceProvided = true;
    }

    public boolean isYearsOfExperienceProvided() {
        return yearsOfExperienceProvided;
    }

    public List<Long> getSkillIds() {
        return skillIds;
    }

    public void setSkillIds(List<Long> skillIds) {
        this.skillIds = skillIds;
        this.skillIdsProvided = true;
    }

    public boolean isSkillIdsProvided() {
        return skillIdsProvided;
    }
}
