package com.devconnect.DevConnect.dto.project;

import java.util.List;

public class DeveloperSummaryDTO {

    private Long developerId;
    private String name;
    private String email;
    private List<String> skills;

    public DeveloperSummaryDTO() {
    }

    public DeveloperSummaryDTO(Long developerId, String name, String email, List<String> skills) {
        this.developerId = developerId;
        this.name = name;
        this.email = email;
        this.skills = skills;
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }
}
