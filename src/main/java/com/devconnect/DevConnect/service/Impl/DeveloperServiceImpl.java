package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;
    private final DeveloperMapper developerMapper;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            SkillRepository skillRepository,
            DeveloperMapper developerMapper) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
        this.developerMapper = developerMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerMapper.toResponseDTOList(developerRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        Developer developer = findDeveloperOrThrow(developerId);
        return developerMapper.toResponseDTO(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill, String name) {
        if (isBlank(skill)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Skill query parameter is required");
        }
        String trimmedSkill = skill.trim();
        List<Developer> matches = isBlank(name)
                ? developerRepository.findDevelopersBySkill(trimmedSkill)
                : developerRepository.findDevelopersBySkillAndName(trimmedSkill, name.trim());
        return developerMapper.toResponseDTOList(matches);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        String name = requireNonBlank(requestDTO.getName(), "name");
        String email = requireNonBlank(requestDTO.getEmail(), "email");
        String phoneNumber = requireNonBlank(requestDTO.getPhoneNumber(), "phoneNumber");
        String bio = requireNonBlank(requestDTO.getBio(), "bio");
        String linkedInUrl = normalizeOptional(requestDTO.getLinkedInUrl());
        String gitHubUrl = normalizeOptional(requestDTO.getGitHubUrl());

        checkUniqueConflicts(null, email, phoneNumber, linkedInUrl, gitHubUrl);

        Developer developer = new Developer();
        developer.setName(name);
        developer.setEmail(email);
        developer.setPhoneNumber(phoneNumber);
        developer.setBio(bio);
        developer.setCity(normalizeOptional(requestDTO.getCity()));
        developer.setYearsOfExperience(requestDTO.getYearsOfExperience());
        developer.setLinkedInURL(linkedInUrl);
        developer.setGithubInURL(gitHubUrl);
        developer.setSkills(resolveSkills(requestDTO.getSkills()));

        Developer saved = developerRepository.save(developer);
        return developerMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        Developer existing = findDeveloperOrThrow(developerId);

        String name = requireNonBlank(requestDTO.getName(), "name");
        String email = requireNonBlank(requestDTO.getEmail(), "email");
        String phoneNumber = requireNonBlank(requestDTO.getPhoneNumber(), "phoneNumber");
        String bio = requireNonBlank(requestDTO.getBio(), "bio");
        String linkedInUrl = normalizeOptional(requestDTO.getLinkedInUrl());
        String gitHubUrl = normalizeOptional(requestDTO.getGitHubUrl());

        checkUniqueConflicts(developerId, email, phoneNumber, linkedInUrl, gitHubUrl);

        existing.setName(name);
        existing.setEmail(email);
        existing.setPhoneNumber(phoneNumber);
        existing.setBio(bio);
        existing.setCity(normalizeOptional(requestDTO.getCity()));
        existing.setYearsOfExperience(requestDTO.getYearsOfExperience());
        existing.setLinkedInURL(linkedInUrl);
        existing.setGithubInURL(gitHubUrl);
        existing.setSkills(resolveSkills(requestDTO.getSkills()));

        Developer saved = developerRepository.save(existing);
        return developerMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        Developer existing = findDeveloperOrThrow(developerId);

        String nextName = requestDTO.isNameSet()
                ? requireNonBlank(requestDTO.getName(), "name")
                : existing.getName();
        String nextEmail = requestDTO.isEmailSet()
                ? requireNonBlank(requestDTO.getEmail(), "email")
                : existing.getEmail();
        String nextPhone = requestDTO.isPhoneNumberSet()
                ? requireNonBlank(requestDTO.getPhoneNumber(), "phoneNumber")
                : existing.getPhoneNumber();
        String nextBio = requestDTO.isBioSet()
                ? requireNonBlank(requestDTO.getBio(), "bio")
                : existing.getBio();
        String nextLinkedIn = requestDTO.isLinkedInUrlSet()
                ? normalizeOptional(requestDTO.getLinkedInUrl())
                : existing.getLinkedInURL();
        String nextGitHub = requestDTO.isGitHubUrlSet()
                ? normalizeOptional(requestDTO.getGitHubUrl())
                : existing.getGithubInURL();

        checkUniqueConflicts(developerId, nextEmail, nextPhone, nextLinkedIn, nextGitHub);

        existing.setName(nextName);
        existing.setEmail(nextEmail);
        existing.setPhoneNumber(nextPhone);
        existing.setBio(nextBio);
        existing.setLinkedInURL(nextLinkedIn);
        existing.setGithubInURL(nextGitHub);

        if (requestDTO.isCitySet()) {
            existing.setCity(normalizeOptional(requestDTO.getCity()));
        }
        if (requestDTO.isYearsOfExperienceSet()) {
            existing.setYearsOfExperience(requestDTO.getYearsOfExperience());
        }
        if (requestDTO.isSkillsSet()) {
            existing.setSkills(resolveSkills(requestDTO.getSkills()));
        }

        Developer saved = developerRepository.save(existing);
        return developerMapper.toResponseDTO(saved);
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Developer not found with id: " + developerId));
    }

    private void checkUniqueConflicts(
            Long excludeDeveloperId,
            String email,
            String phoneNumber,
            String linkedInUrl,
            String gitHubUrl) {
        assertNotConflicting(developerRepository.findByEmail(email), excludeDeveloperId,
                "Developer already exists with email: " + email);
        assertNotConflicting(developerRepository.findByPhoneNumber(phoneNumber), excludeDeveloperId,
                "Developer already exists with phoneNumber: " + phoneNumber);
        if (linkedInUrl != null) {
            assertNotConflicting(developerRepository.findByLinkedInURL(linkedInUrl), excludeDeveloperId,
                    "Developer already exists with linkedInUrl: " + linkedInUrl);
        }
        if (gitHubUrl != null) {
            assertNotConflicting(developerRepository.findByGithubInURL(gitHubUrl), excludeDeveloperId,
                    "Developer already exists with gitHubUrl: " + gitHubUrl);
        }
    }

    private void assertNotConflicting(Optional<Developer> match, Long excludeId, String message) {
        if (match.isPresent() && (excludeId == null || !match.get().getDeveloperId().equals(excludeId))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, message);
        }
    }

    private List<Skill> resolveSkills(List<String> rawSkills) {
        if (rawSkills == null || rawSkills.isEmpty()) {
            return new ArrayList<>();
        }
        Map<String, String> uniqueNames = new LinkedHashMap<>();
        for (String raw : rawSkills) {
            if (!isBlank(raw)) {
                String trimmed = raw.trim();
                uniqueNames.putIfAbsent(trimmed.toLowerCase(Locale.ROOT), trimmed);
            }
        }
        List<Skill> resolved = new ArrayList<>();
        for (String skillName : uniqueNames.values()) {
            Skill skill = skillRepository.findByNameIgnoreCase(skillName)
                    .orElseGet(() -> skillRepository.save(new Skill(skillName, "General")));
            resolved.add(skill);
        }
        return resolved;
    }

    private String requireNonBlank(String value, String fieldName) {
        if (isBlank(value)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " must not be null or blank");
        }
        return value.trim();
    }

    private String normalizeOptional(String value) {
        return isBlank(value) ? null : value.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
