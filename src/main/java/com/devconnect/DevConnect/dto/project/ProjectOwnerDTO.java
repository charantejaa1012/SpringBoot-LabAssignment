package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Developer;

/**
 * Bounded summary DTO representing a project's owner without exposing the full Developer entity graph.
 */
public class ProjectOwnerDTO {

    private Long id;
    private String name;
    private String email;

    public ProjectOwnerDTO() {}

    public ProjectOwnerDTO(Long id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public static ProjectOwnerDTO from(Developer owner) {
        if (owner == null) {
            return null;
        }
        return new ProjectOwnerDTO(
                owner.getDeveloperId(),
                owner.getName(),
                owner.getEmail()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
