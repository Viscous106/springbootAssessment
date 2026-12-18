package com.devconnect.DevConnect;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.Impl.DeveloperServiceImpl;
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
class DeveloperServiceImplTest {

    @Mock
    private DeveloperRepository developerRepository;

    @Mock
    private SkillRepository skillRepository;

    private DeveloperServiceImpl developerService;

    @BeforeEach
    void setUp() {
        developerService = new DeveloperServiceImpl(developerRepository, new SkillResolver(skillRepository));
    }

    @Test
    void createDeveloperRejectsDuplicateEmailOrPhone() {
        when(developerRepository.existsByEmailOrPhoneNumber("a@b.com", "+919999999999")).thenReturn(true);

        CreateDeveloperRequestDTO request = new CreateDeveloperRequestDTO();
        request.setName("Yash");
        request.setEmail("a@b.com");
        request.setPhoneNumber("+919999999999");
        request.setBio("Java dev");

        assertThrows(DuplicateResourceException.class, () -> developerService.createDeveloper(request));
    }

    @Test
    void patchDeveloperUpdatesOnlyProvidedFields() {
        Developer existing = new Developer();
        existing.setDeveloperId(1L);
        existing.setName("Yash");
        existing.setEmail("a@b.com");
        existing.setPhoneNumber("+919999999999");
        existing.setBio("Backend developer");
        existing.setSkills(List.of(new Skill("Java", "General")));

        when(developerRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(developerRepository.saveAndFlush(any(Developer.class))).thenAnswer(inv -> inv.getArgument(0));

        PatchDeveloperRequestDTO patch = new PatchDeveloperRequestDTO();
        patch.setBio("Spring Boot developer");

        DeveloperResponseDTO response = developerService.updateDeveloper(1L, patch);
        assertEquals("Yash", response.getName());
        assertEquals("Spring Boot developer", response.getBio());
        assertEquals(List.of("Java"), response.getSkills());
    }

    @Test
    void getDeveloperByIdThrowsWhenMissing() {
        when(developerRepository.findById(404L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> developerService.getDeveloperById(404L));
    }
}
