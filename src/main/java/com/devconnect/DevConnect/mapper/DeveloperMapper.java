package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class DeveloperMapper {

    public DeveloperResponseDTO toResponseDTO(Developer developer) {
        if (developer == null) {
            return null;
        }
        DeveloperResponseDTO dto = new DeveloperResponseDTO();
        dto.setDeveloperId(developer.getDeveloperId());
        dto.setName(developer.getName());
        dto.setEmail(developer.getEmail());
        dto.setPhoneNumber(developer.getPhoneNumber());
        dto.setBio(developer.getBio());
        dto.setCity(developer.getCity());
        dto.setLinkedInUrl(developer.getLinkedInURL());
        dto.setGitHubUrl(developer.getGithubInURL());
        dto.setYearsOfExperience(developer.getYearsOfExperience());
        dto.setCreatedAt(developer.getCreatedAt());
        dto.setUpdatedAt(developer.getUpdatedAt());

        List<String> skillNames = developer.getSkills() == null
                ? Collections.emptyList()
                : developer.getSkills().stream()
                        .map(Skill::getName)
                        .toList();
        dto.setSkills(skillNames);
        return dto;
    }

    public List<DeveloperResponseDTO> toResponseDTOList(List<Developer> developers) {
        if (developers == null) {
            return Collections.emptyList();
        }
        return developers.stream()
                .map(this::toResponseDTO)
                .toList();
    }
}
