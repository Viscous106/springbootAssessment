package com.devconnect.DevConnect;

import com.devconnect.DevConnect.controller.ProjectController;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.service.ProjectService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ProjectControllerTest {

    @Mock
    private ProjectService projectService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ProjectController(projectService)).build();
    }

    @Test
    void createListSearchAndNotFoundEndpoints() throws Exception {
        Developer owner = new Developer();
        owner.setDeveloperId(1L);
        owner.setName("Yash");

        Project project = new Project();
        project.setProjectId(1L);
        project.setProjectTitle("DevConnect API");
        project.setDescription("Developer community backend");
        project.setGithubUrl("https://github.com/viscous106/springbootAssessment");
        project.setOwner(owner);
        project.setTechStack(List.of(new Skill("Java", "General")));

        ProjectResponseDTO dto = ProjectResponseDTO.from(project);
        when(projectService.createProject(any())).thenReturn(dto);
        when(projectService.getAllProjects()).thenReturn(List.of(dto));
        when(projectService.getProjectsBySkill("Java")).thenReturn(List.of(dto));
        when(projectService.getProjectsByDeveloperId(1L)).thenReturn(List.of(dto));
        when(projectService.updateProject(eq(1L), any())).thenReturn(dto);
        when(projectService.getProjectById(99L)).thenThrow(new ResourceNotFoundException("Project", "id", 99L));

        String body = """
                {
                  "projectTitle": "DevConnect API",
                  "description": "Developer community backend",
                  "githubUrl": "https://github.com/viscous106/springbootAssessment",
                  "ownerId": 1,
                  "techStack": ["Java"]
                }
                """;

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.projectTitle").value("DevConnect API"))
                .andExpect(jsonPath("$.ownerName").value("Yash"));

        mockMvc.perform(get("/api/v1/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/api/v1/projects/search").param("skill", "Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].techStack[0]").value("Java"));

        mockMvc.perform(get("/api/v1/projects/developers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].ownerId").value(1));

        mockMvc.perform(patch("/api/v1/projects/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"projectTitle\": \"DevConnect API\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        mockMvc.perform(get("/api/v1/projects/99"))
                .andExpect(status().isNotFound());
    }
}
