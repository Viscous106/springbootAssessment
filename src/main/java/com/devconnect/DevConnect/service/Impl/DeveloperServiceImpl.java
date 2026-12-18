package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillResolver skillResolver) {
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request) {
        validateRequiredFields(request.getName(), request.getEmail(), request.getPhoneNumber(), request.getBio());

        if (developerRepository.existsByEmailOrPhoneNumber(request.getEmail(), request.getPhoneNumber())) {
            throw new DuplicateResourceException("Developer with the same email or phone number already exists");
        }

        Developer developer = new Developer();
        applyFullFields(
                developer,
                request.getName(),
                request.getEmail(),
                request.getPhoneNumber(),
                request.getBio(),
                request.getGithubUrl(),
                request.getLinkedInUrl(),
                request.getYearsOfExperience(),
                request.getSkills()
        );

        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        Developer developer = findDeveloperOrThrow(developerId);
        return DeveloperResponseDTO.from(developer);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO request) {
        Developer developer = findDeveloperOrThrow(developerId);
        validateRequiredFields(request.getName(), request.getEmail(), request.getPhoneNumber(), request.getBio());
        checkDuplicateForUpdate(developerId, request.getEmail(), request.getPhoneNumber());

        applyFullFields(
                developer,
                request.getName(),
                request.getEmail(),
                request.getPhoneNumber(),
                request.getBio(),
                request.getGithubUrl(),
                request.getLinkedInUrl(),
                request.getYearsOfExperience(),
                request.getSkills()
        );

        return DeveloperResponseDTO.from(developerRepository.saveAndFlush(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO request) {
        Developer developer = findDeveloperOrThrow(developerId);
        checkDuplicateForUpdate(developerId, request.getEmail(), request.getPhoneNumber());

        if (request.getName() != null) {
            if (request.getName().isBlank()) {
                throw new BadRequestException("Name cannot be blank");
            }
            developer.setName(request.getName());
        }
        if (request.getEmail() != null) {
            if (request.getEmail().isBlank()) {
                throw new BadRequestException("Email cannot be blank");
            }
            developer.setEmail(request.getEmail());
        }
        if (request.getPhoneNumber() != null) {
            if (request.getPhoneNumber().isBlank()) {
                throw new BadRequestException("Phone number cannot be blank");
            }
            developer.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getBio() != null) {
            if (request.getBio().isBlank()) {
                throw new BadRequestException("Bio cannot be blank");
            }
            developer.setBio(request.getBio());
        }
        if (request.getGithubUrl() != null) {
            developer.setGitHubURL(request.getGithubUrl());
        }
        if (request.getLinkedInUrl() != null) {
            developer.setLinkedInURL(request.getLinkedInUrl());
        }
        if (request.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.getSkills() != null) {
            developer.setSkills(skillResolver.resolveSkills(request.getSkills()));
        }

        return DeveloperResponseDTO.from(developerRepository.saveAndFlush(developer));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return developerRepository.findBySkillName(skill.trim()).stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
    }

    private void validateRequiredFields(String name, String email, String phoneNumber, String bio) {
        if (isBlank(name) || isBlank(email) || isBlank(phoneNumber) || isBlank(bio)) {
            throw new BadRequestException("Name, email, phoneNumber, and bio are required");
        }
    }

    private void checkDuplicateForUpdate(Long developerId, String email, String phoneNumber) {
        if (email != null && developerRepository.existsByEmailAndDeveloperIdNot(email, developerId)) {
            throw new DuplicateResourceException("Another developer with this email already exists");
        }
        if (phoneNumber != null && developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId)) {
            throw new DuplicateResourceException("Another developer with this phone number already exists");
        }
    }

    private void applyFullFields(
            Developer developer,
            String name,
            String email,
            String phoneNumber,
            String bio,
            String githubUrl,
            String linkedInUrl,
            Double yearsOfExperience,
            List<String> skills
    ) {
        developer.setName(name);
        developer.setEmail(email);
        developer.setPhoneNumber(phoneNumber);
        developer.setBio(bio);
        developer.setGitHubURL(githubUrl);
        developer.setLinkedInURL(linkedInUrl);
        developer.setYearsOfExperience(yearsOfExperience);
        developer.setSkills(skillResolver.resolveSkills(skills));
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
