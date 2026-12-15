package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectMemberRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.MemberRole;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final ProjectMapper projectMapper;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            ProjectMapper projectMapper) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.projectMapper = projectMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectMapper.toResponseDTOList(projectRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long projectId) {
        Project project = findProjectOrThrow(projectId);
        return projectMapper.toResponseDTO(project);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        if (skill == null || skill.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Skill query parameter is required");
        }
        List<Project> projects = projectRepository.findProjectsBySkill(skill.trim());
        return projectMapper.toResponseDTOList(projects);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Developer not found with id: " + developerId);
        }
        List<Project> projects = projectRepository.findProjectsByDeveloperId(developerId);
        return projectMapper.toResponseDTOList(projects);
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        String title = requireNonBlank(requestDTO.getTitle(), "title");
        String description = requireNonBlank(requestDTO.getDescription(), "description");
        Long ownerId = requireNonNull(requestDTO.getOwnerId(), "ownerId");
        ProjectStatus status = requestDTO.getStatus() != null ? requestDTO.getStatus() : ProjectStatus.OPEN;

        Developer owner = findDeveloperOrThrow(ownerId, "Owner developer not found with id: " + ownerId);

        Project project = new Project();
        project.setTitle(title);
        project.setDescription(description);
        project.setStatus(status);
        project.setOwner(owner);
        reconcileMembers(project, requestDTO.getMembers());

        Project saved = projectRepository.save(project);
        return projectMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        Project existing = findProjectOrThrow(projectId);

        String title = requireNonBlank(requestDTO.getTitle(), "title");
        String description = requireNonBlank(requestDTO.getDescription(), "description");
        ProjectStatus status = requireNonNull(requestDTO.getStatus(), "status");
        Long ownerId = requireNonNull(requestDTO.getOwnerId(), "ownerId");

        Developer owner = findDeveloperOrThrow(ownerId, "Owner developer not found with id: " + ownerId);

        existing.setTitle(title);
        existing.setDescription(description);
        existing.setStatus(status);
        existing.setOwner(owner);
        reconcileMembers(existing, requestDTO.getMembers());

        Project saved = projectRepository.save(existing);
        return projectMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        Project existing = findProjectOrThrow(projectId);

        if (requestDTO.isTitleSet()) {
            existing.setTitle(requireNonBlank(requestDTO.getTitle(), "title"));
        }
        if (requestDTO.isDescriptionSet()) {
            existing.setDescription(requireNonBlank(requestDTO.getDescription(), "description"));
        }
        if (requestDTO.isStatusSet()) {
            existing.setStatus(requireNonNull(requestDTO.getStatus(), "status"));
        }
        if (requestDTO.isOwnerIdSet()) {
            Long ownerId = requireNonNull(requestDTO.getOwnerId(), "ownerId");
            Developer owner = findDeveloperOrThrow(ownerId, "Owner developer not found with id: " + ownerId);
            existing.setOwner(owner);
        }
        if (requestDTO.isMembersSet()) {
            reconcileMembers(existing, requestDTO.getMembers());
        }

        Project saved = projectRepository.save(existing);
        return projectMapper.toResponseDTO(saved);
    }

    private void reconcileMembers(Project project, List<ProjectMemberRequestDTO> requestedMembers) {
        if (requestedMembers == null || requestedMembers.isEmpty()) {
            project.getMembers().clear();
            return;
        }

        Set<Long> seenDeveloperIds = new HashSet<>();
        Map<Long, MemberRole> desiredRoles = new HashMap<>();
        for (ProjectMemberRequestDTO memberReq : requestedMembers) {
            if (memberReq == null || memberReq.getDeveloperId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Each project member must specify developerId");
            }
            Long devId = memberReq.getDeveloperId();
            if (!seenDeveloperIds.add(devId)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Duplicate member developerId in project members: " + devId);
            }
            MemberRole role = memberReq.getMemberRole() != null ? memberReq.getMemberRole() : MemberRole.CONTRIBUTOR;
            desiredRoles.put(devId, role);
        }

        project.getMembers().removeIf(existing ->
                !desiredRoles.containsKey(existing.getDeveloper().getDeveloperId()));

        Map<Long, ProjectMember> existingByDevId = new HashMap<>();
        for (ProjectMember existingMember : project.getMembers()) {
            existingByDevId.put(existingMember.getDeveloper().getDeveloperId(), existingMember);
        }

        for (ProjectMemberRequestDTO memberReq : requestedMembers) {
            Long devId = memberReq.getDeveloperId();
            MemberRole role = desiredRoles.get(devId);
            ProjectMember existingMember = existingByDevId.get(devId);
            if (existingMember != null) {
                existingMember.setMemberRole(role);
            } else {
                Developer memberDev = findDeveloperOrThrow(devId, "Member developer not found with id: " + devId);
                ProjectMember newMember = new ProjectMember();
                newMember.setProject(project);
                newMember.setDeveloper(memberDev);
                newMember.setMemberRole(role);
                project.getMembers().add(newMember);
            }
        }
    }

    private Project findProjectOrThrow(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Project not found with id: " + projectId));
    }

    private Developer findDeveloperOrThrow(Long developerId, String notFoundMessage) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, notFoundMessage));
    }

    private String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " must not be null or blank");
        }
        return value.trim();
    }

    private <T> T requireNonNull(T value, String fieldName) {
        if (value == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " must not be null");
        }
        return value;
    }
}
