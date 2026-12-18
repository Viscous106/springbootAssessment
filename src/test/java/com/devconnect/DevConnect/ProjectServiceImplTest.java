package com.devconnect.DevConnect;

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
import com.devconnect.DevConnect.service.Impl.ProjectServiceImpl;
import com.devconnect.DevConnect.service.Impl.SkillResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectServiceImplTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private DeveloperRepository developerRepository;

    @Mock
    private SkillRepository skillRepository;

    private ProjectServiceImpl projectService;

    @BeforeEach
    void setUp() {
        projectService = new ProjectServiceImpl(projectRepository, developerRepository, new SkillResolver(skillRepository));
    }

    @Test
    void createProjectAndFetchById() {
        Developer owner = makeDeveloper(1L, "Yash");
        when(developerRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(skillRepository.findByNameIgnoreCase("Java")).thenReturn(Optional.of(new Skill("Java", "General")));
        when(projectRepository.save(any(Project.class))).thenAnswer(inv -> {
            Project saved = inv.getArgument(0);
            saved.setProjectId(10L);
            return saved;
        });

        CreateProjectRequestDTO request = new CreateProjectRequestDTO();
        request.setProjectTitle("DevConnect");
        request.setDescription("Backend API");
        request.setGithubUrl("https://github.com/viscous106/springbootAssessment");
        request.setOwnerId(1L);
        request.setTechStack(List.of("Java"));

        ProjectResponseDTO response = projectService.createProject(request);

        assertEquals(10L, response.getId());
        assertEquals("DevConnect", response.getProjectTitle());
        assertEquals(1L, response.getOwnerId());
        assertEquals("Yash", response.getOwnerName());
        assertEquals(List.of("Java"), response.getTechStack());
    }

    @Test
    void replaceAndPatchProjectPreserveExpectedFields() {
        Developer owner = makeDeveloper(1L, "Yash");
        Project existing = new Project();
        existing.setProjectId(5L);
        existing.setProjectTitle("Old Title");
        existing.setDescription("Old Description");
        existing.setGithubUrl("https://github.com/old");
        existing.setOwner(owner);
        existing.setTechStack(List.of(new Skill("Java", "General")));

        when(projectRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(developerRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(skillRepository.findByNameIgnoreCase("Spring Boot")).thenReturn(Optional.of(new Skill("Spring Boot", "General")));
        when(projectRepository.saveAndFlush(any(Project.class))).thenAnswer(inv -> inv.getArgument(0));

        UpdateProjectRequestDTO putDto = new UpdateProjectRequestDTO();
        putDto.setProjectTitle("New Title");
        putDto.setDescription("New Description");
        putDto.setOwnerId(1L);
        putDto.setTechStack(List.of("Spring Boot"));

        ProjectResponseDTO replaced = projectService.replaceProject(5L, putDto);
        assertEquals("New Title", replaced.getProjectTitle());
        assertNull(replaced.getGithubUrl());
        assertEquals(List.of("Spring Boot"), replaced.getTechStack());

        PatchProjectRequestDTO patchDto = new PatchProjectRequestDTO();
        patchDto.setGithubUrl("https://github.com/updated");

        ProjectResponseDTO patched = projectService.updateProject(5L, patchDto);
        assertEquals("New Title", patched.getProjectTitle());
        assertEquals("New Description", patched.getDescription());
        assertEquals("https://github.com/updated", patched.getGithubUrl());
        assertEquals(List.of("Spring Boot"), patched.getTechStack());
    }

    @Test
    void unknownProjectThrowsNotFound() {
        when(projectRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> projectService.getProjectById(99L));
    }

    @Test
    void getProjectsByDeveloperThrowsWhenDeveloperMissing() {
        when(developerRepository.existsById(99L)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> projectService.getProjectsByDeveloperId(99L));
    }

    private Developer makeDeveloper(Long id, String name) {
        Developer developer = new Developer();
        developer.setDeveloperId(id);
        developer.setName(name);
        return developer;
    }
}
