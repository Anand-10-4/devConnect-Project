package com.devconnect.DevConnect.dto.developer;

import java.util.List;

public class CreateDeveloperRequestDTO {

    private String name;
    private String email;
    private String phoneNumber;
    private String bio;
    private String city;
    private List<String> skills;
    private Double yearsOfExperience;
    private String gitHubUrl;
    private String linkedInUrl;

    public CreateDeveloperRequestDTO() {
    }

    public CreateDeveloperRequestDTO(
            String name,
            String email,
            String phoneNumber,
            String bio,
            String city,
            List<String> skills,
            Double yearsOfExperience,
            String gitHubUrl,
            String linkedInUrl) {
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.bio = bio;
        this.city = city;
        this.skills = skills;
        this.yearsOfExperience = yearsOfExperience;
        this.gitHubUrl = gitHubUrl;
        this.linkedInUrl = linkedInUrl;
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

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
    }
}
