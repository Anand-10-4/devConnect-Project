package com.devconnect.DevConnect.dto.developer;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.List;

public class PatchDeveloperRequestDTO {

    private String name;
    private String email;
    private String phoneNumber;
    private String bio;
    private String city;
    private List<String> skills;
    private Double yearsOfExperience;
    private String gitHubUrl;
    private String linkedInUrl;

    @JsonIgnore
    private boolean nameSet;
    @JsonIgnore
    private boolean emailSet;
    @JsonIgnore
    private boolean phoneNumberSet;
    @JsonIgnore
    private boolean bioSet;
    @JsonIgnore
    private boolean citySet;
    @JsonIgnore
    private boolean skillsSet;
    @JsonIgnore
    private boolean yearsOfExperienceSet;
    @JsonIgnore
    private boolean gitHubUrlSet;
    @JsonIgnore
    private boolean linkedInUrlSet;

    public PatchDeveloperRequestDTO() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.nameSet = true;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.emailSet = true;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        this.phoneNumberSet = true;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
        this.bioSet = true;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
        this.citySet = true;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
        this.skillsSet = true;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
        this.yearsOfExperienceSet = true;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
        this.gitHubUrlSet = true;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
        this.linkedInUrlSet = true;
    }

    public boolean isNameSet() {
        return nameSet;
    }

    public boolean isEmailSet() {
        return emailSet;
    }

    public boolean isPhoneNumberSet() {
        return phoneNumberSet;
    }

    public boolean isBioSet() {
        return bioSet;
    }

    public boolean isCitySet() {
        return citySet;
    }

    public boolean isSkillsSet() {
        return skillsSet;
    }

    public boolean isYearsOfExperienceSet() {
        return yearsOfExperienceSet;
    }

    public boolean isGitHubUrlSet() {
        return gitHubUrlSet;
    }

    public boolean isLinkedInUrlSet() {
        return linkedInUrlSet;
    }
}
