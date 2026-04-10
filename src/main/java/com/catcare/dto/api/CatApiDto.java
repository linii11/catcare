package com.catcare.dto.api;

import java.time.LocalDateTime;

public class CatApiDto {
    private Long id;
    private String name;
    private String gender;
    private String age;
    private String coatColor;
    private String personality;
    private String location;
    private String healthStatus;
    private String vaccination;
    private String neutered;
    private String adoptionStatus;
    private String adopterInfo;
    private String adoptionNote;
    private String status;
    private Boolean hot;
    private String coverImageUrl;
    private LocalDateTime adoptionTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getAge() { return age; }
    public void setAge(String age) { this.age = age; }
    public String getCoatColor() { return coatColor; }
    public void setCoatColor(String coatColor) { this.coatColor = coatColor; }
    public String getPersonality() { return personality; }
    public void setPersonality(String personality) { this.personality = personality; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getHealthStatus() { return healthStatus; }
    public void setHealthStatus(String healthStatus) { this.healthStatus = healthStatus; }
    public String getVaccination() { return vaccination; }
    public void setVaccination(String vaccination) { this.vaccination = vaccination; }
    public String getNeutered() { return neutered; }
    public void setNeutered(String neutered) { this.neutered = neutered; }
    public String getAdoptionStatus() { return adoptionStatus; }
    public void setAdoptionStatus(String adoptionStatus) { this.adoptionStatus = adoptionStatus; }
    public String getAdopterInfo() { return adopterInfo; }
    public void setAdopterInfo(String adopterInfo) { this.adopterInfo = adopterInfo; }
    public String getAdoptionNote() { return adoptionNote; }
    public void setAdoptionNote(String adoptionNote) { this.adoptionNote = adoptionNote; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Boolean getHot() { return hot; }
    public void setHot(Boolean hot) { this.hot = hot; }
    public String getCoverImageUrl() { return coverImageUrl; }
    public void setCoverImageUrl(String coverImageUrl) { this.coverImageUrl = coverImageUrl; }
    public LocalDateTime getAdoptionTime() { return adoptionTime; }
    public void setAdoptionTime(LocalDateTime adoptionTime) { this.adoptionTime = adoptionTime; }
}

