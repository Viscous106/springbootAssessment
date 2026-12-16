package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;

import java.time.LocalDateTime;
import java.util.List;

public class ProjectResponseDTO {

    private Long id;
    private String projectTitle;
    private String description;
    private String githubUrl;
    private Long ownerId;
    private String ownerName;
    private List<String> techStack;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ProjectResponseDTO() {}

    public static ProjectResponseDTO from(Project project) {
        ProjectResponseDTO response = new ProjectResponseDTO();
        response.id = project.getProjectId();
        response.projectTitle = project.getProjectTitle();
        response.description = project.getDescription();
        response.githubUrl = project.getGithubUrl();
        if (project.getOwner() != null) {
            response.ownerId = project.getOwner().getDeveloperId();
            response.ownerName = project.getOwner().getName();
        }
        response.techStack = project.getTechStack() == null
                ? List.of()
                : project.getTechStack().stream()
                        .map(Skill::getName)
                        .sorted()
                        .toList();
        response.createdAt = project.getCreatedAt();
        response.updatedAt = project.getUpdatedAt();
        return response;
    }

    public Long getId() {
        return id;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public String getDescription() {
        return description;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
