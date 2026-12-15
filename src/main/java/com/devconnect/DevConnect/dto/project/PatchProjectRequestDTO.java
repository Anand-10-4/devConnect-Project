package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.List;

public class PatchProjectRequestDTO {

    private String title;
    private String description;
    private ProjectStatus status;
    private Long ownerId;
    private List<ProjectMemberRequestDTO> members;

    @JsonIgnore
    private boolean titleSet;
    @JsonIgnore
    private boolean descriptionSet;
    @JsonIgnore
    private boolean statusSet;
    @JsonIgnore
    private boolean ownerIdSet;
    @JsonIgnore
    private boolean membersSet;

    public PatchProjectRequestDTO() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
        this.titleSet = true;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.descriptionSet = true;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
        this.statusSet = true;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.ownerIdSet = true;
    }

    public List<ProjectMemberRequestDTO> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberRequestDTO> members) {
        this.members = members;
        this.membersSet = true;
    }

    public boolean isTitleSet() {
        return titleSet;
    }

    public boolean isDescriptionSet() {
        return descriptionSet;
    }

    public boolean isStatusSet() {
        return statusSet;
    }

    public boolean isOwnerIdSet() {
        return ownerIdSet;
    }

    public boolean isMembersSet() {
        return membersSet;
    }
}
