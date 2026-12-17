package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    /**
     * Checks whether the given owner already has a project with the same title (case-insensitive).
     */
    boolean existsByProjectTitleIgnoreCaseAndOwnerDeveloperId(String projectTitle, Long ownerId);

    /**
     * Checks whether the given owner already has another project (excluding projectId) with the same title.
     */
    boolean existsByProjectTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot(
            String projectTitle,
            Long ownerId,
            Long projectId
    );

    /**
     * Finds distinct projects whose tech stack contains the given skill name (case-insensitive).
     */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Project> findProjectsBySkill(@Param("skillName") String skillName);

    /**
     * Finds distinct projects whose tech stack contains any of the given lowercase skill names.
     */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s WHERE LOWER(s.name) IN :skillNames")
    List<Project> findProjectsBySkillNames(@Param("skillNames") List<String> skillNames);

    /**
     * Finds distinct projects owned by or having the given developer as a member.
     */
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members m " +
            "WHERE p.owner.developerId = :developerId OR m.developer.developerId = :developerId")
    List<Project> findProjectsByDeveloperId(@Param("developerId") Long developerId);
}
