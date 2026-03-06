package com.catcare.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "cat")
public class Cat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(length = 10)
    private String gender;

    @Column(length = 20)
    private String age;

    @Column(name = "breed", length = 20)
    private String coatColor;

    @Column(length = 200)
    private String personality;

    @Column(length = 50)
    private String location;

    @Column(name = "health_status", length = 100)
    private String healthStatus;

    @Column(name = "vaccination", length = 200)
    private String vaccination;

    @Column(name = "neutered", length = 20)
    private String neutered;

    @Column(name = "adoption_status", length = 20)
    private String adoptionStatus;

    @Column(name = "adopter_info", length = 200)
    private String adopterInfo;

    @Column(name = "adoption_time")
    private LocalDateTime adoptionTime;

    @Column(name = "adoption_note", length = 500)
    private String adoptionNote;

    @Column(name = "cover_image_url", length = 255)
    private String coverImageUrl;

    @Column(name = "is_hot")
    private Boolean hot;

    @Column(length = 20)
    private String status;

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
    public LocalDateTime getAdoptionTime() { return adoptionTime; }
    public void setAdoptionTime(LocalDateTime adoptionTime) { this.adoptionTime = adoptionTime; }
    public String getAdoptionNote() { return adoptionNote; }
    public void setAdoptionNote(String adoptionNote) { this.adoptionNote = adoptionNote; }
    public String getCoverImageUrl() { return coverImageUrl; }
    public void setCoverImageUrl(String coverImageUrl) { this.coverImageUrl = coverImageUrl; }
    public Boolean getHot() { return hot; }
    public void setHot(Boolean hot) { this.hot = hot; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
