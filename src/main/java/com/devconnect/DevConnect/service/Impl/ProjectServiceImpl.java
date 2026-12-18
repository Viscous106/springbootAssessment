package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillResolver skillResolver
    ) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {
        validateRequiredFields(request.getProjectTitle(), request.getDescription(), request.getOwnerId());
        Developer owner = findDeveloperOrThrow(request.getOwnerId());

        Project project = new Project();
        applyFullFields(
                project,
                request.getProjectTitle(),
                request.getDescription(),
                request.getGithubUrl(),
                owner,
                request.getTechStack()
        );

        return ProjectResponseDTO.from(projectRepository.save(project));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long projectId) {
        Project project = findProjectOrThrow(projectId);
        return ProjectResponseDTO.from(project);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO request) {
        Project project = findProjectOrThrow(projectId);
        validateRequiredFields(request.getProjectTitle(), request.getDescription(), request.getOwnerId());
        Developer owner = findDeveloperOrThrow(request.getOwnerId());

        applyFullFields(
                project,
                request.getProjectTitle(),
                request.getDescription(),
                request.getGithubUrl(),
                owner,
                request.getTechStack()
        );

        return ProjectResponseDTO.from(projectRepository.saveAndFlush(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO request) {
        Project project = findProjectOrThrow(projectId);

        if (request.getProjectTitle() != null) {
            if (request.getProjectTitle().isBlank()) {
                throw new BadRequestException("Project title cannot be blank");
            }
            project.setProjectTitle(request.getProjectTitle());
        }
        if (request.getDescription() != null) {
            if (request.getDescription().isBlank()) {
                throw new BadRequestException("Description cannot be blank");
            }
            project.setDescription(request.getDescription());
        }
        if (request.getGithubUrl() != null) {
            project.setGithubUrl(request.getGithubUrl());
        }
        if (request.getOwnerId() != null) {
            project.setOwner(findDeveloperOrThrow(request.getOwnerId()));
        }
        if (request.getTechStack() != null) {
            project.setTechStack(skillResolver.resolveSkills(request.getTechStack()));
        }

        return ProjectResponseDTO.from(projectRepository.saveAndFlush(project));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return projectRepository.findBySkillName(skill.trim()).stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer", "id", developerId);
        }
        return projectRepository.findByOwnerDeveloperId(developerId).stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    private Project findProjectOrThrow(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", projectId));
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
    }

    private void validateRequiredFields(String projectTitle, String description, Long ownerId) {
        if (projectTitle == null || projectTitle.isBlank()
                || description == null || description.isBlank()
                || ownerId == null) {
            throw new BadRequestException("projectTitle, description, and ownerId are required");
        }
    }

    private void applyFullFields(
            Project project,
            String projectTitle,
            String description,
            String githubUrl,
            Developer owner,
            List<String> techStack
    ) {
        project.setProjectTitle(projectTitle);
        project.setDescription(description);
        project.setGithubUrl(githubUrl);
        project.setOwner(owner);
        project.setTechStack(skillResolver.resolveSkills(techStack));
    }
}
