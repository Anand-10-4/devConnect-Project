package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.project.DeveloperSummaryDTO;
import com.devconnect.DevConnect.dto.project.ProjectMemberResponseDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class ProjectMapper {

    public ProjectResponseDTO toResponseDTO(Project project) {
        if (project == null) {
            return null;
        }
        ProjectResponseDTO dto = new ProjectResponseDTO();
        dto.setProjectId(project.getProjectId());
        dto.setTitle(project.getTitle());
        dto.setDescription(project.getDescription());
        dto.setStatus(project.getStatus());
        dto.setOwner(toDeveloperSummary(project.getOwner()));
        dto.setMembers(toMemberResponses(project.getMembers()));
        dto.setCreatedAt(project.getCreatedAt());
        dto.setUpdatedAt(project.getUpdatedAt());
        return dto;
    }

    public List<ProjectResponseDTO> toResponseDTOList(List<Project> projects) {
        if (projects == null) {
            return Collections.emptyList();
        }
        return projects.stream()
                .map(this::toResponseDTO)
                .toList();
    }

    private DeveloperSummaryDTO toDeveloperSummary(Developer owner) {
        if (owner == null) {
            return null;
        }
        List<String> skills = owner.getSkills() == null
                ? Collections.emptyList()
                : owner.getSkills().stream()
                        .map(Skill::getName)
                        .toList();
        return new DeveloperSummaryDTO(
                owner.getDeveloperId(),
                owner.getName(),
                owner.getEmail(),
                skills
        );
    }

    private List<ProjectMemberResponseDTO> toMemberResponses(List<ProjectMember> members) {
        if (members == null) {
            return Collections.emptyList();
        }
        return members.stream()
                .map(this::toMemberResponse)
                .toList();
    }

    private ProjectMemberResponseDTO toMemberResponse(ProjectMember member) {
        Developer dev = member.getDeveloper();
        return new ProjectMemberResponseDTO(
                dev != null ? dev.getDeveloperId() : null,
                dev != null ? dev.getName() : null,
                dev != null ? dev.getEmail() : null,
                member.getMemberRole(),
                member.getJoinedAt()
        );
    }
}
