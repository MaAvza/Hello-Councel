package com.lawoffice.legalconsultationplatform.entities;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity representing lawyer-specific profile information.
 * Now a separate entity instead of embedded.
 */
@Entity
@Table(name = "lawyer_profiles")
public class LawyerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "license_number", unique = true, nullable = false, length = 50)
    private String licenseNumber;

    @Column(name = "specialization", length = 100)
    private String specialization;

    @Column(name = "years_experience", length = 20)
    private String yearsExperience;

    @Column(name = "bio", length = 1000)
    @Lob
    private String bio;

    @Column(name = "verified")
    private Boolean verified;

    @Column(name = "created_date", nullable = false)
    private LocalDateTime createdDate;

    // ============================================================================
    // CONSTRUCTORS
    // ============================================================================

    public LawyerProfile() {
        this.verified = false;
        this.createdDate = LocalDateTime.now();
    }

    public LawyerProfile(User user, String licenseNumber, String specialization,
                         String yearsExperience, String bio) {
        this.user = user;
        this.licenseNumber = licenseNumber;
        this.specialization = specialization;
        this.yearsExperience = yearsExperience;
        this.bio = bio;
        this.verified = false;
        this.createdDate = LocalDateTime.now();
    }

    // ============================================================================
    // BUSINESS METHODS
    // ============================================================================

    /*
    removed - display related methods
     */

    /**
     * Checks if the lawyer profile is verified.
     */
    public boolean isVerified() {
        return Boolean.TRUE.equals(verified);
    }

    public void setVerified(Boolean verified) {
        this.verified = verified;
    }
    /**
     * Marks the lawyer profile as verified.
     */
    public void verify(String notes) {
        this.verified = true;
    }

    /**
     * Gets the experience level category.
     */
    public String getExperienceLevel() {
        if (yearsExperience == null || yearsExperience.trim().isEmpty()) {
            return "Unknown";
        }

        String experience = yearsExperience.toLowerCase();
        if (experience.contains("0-1") || experience.contains("less than 1")) {
            return "Entry Level";
        } else if (experience.contains("1-3") || experience.contains("2-3")) {
            return "Junior";
        } else if (experience.contains("3-5") || experience.contains("4-5")) {
            return "Mid-Level";
        } else if (experience.contains("5+") || experience.contains("more than 5")) {
            return "Senior";
        } else {
            return "Experienced";
        }
    }

    /**
     * Validates the license number format.
     */
    public boolean isValidLicenseFormat() {
        return licenseNumber != null &&
                licenseNumber.matches("^[A-Z]{2}-\\d{4}-\\d{5}$");
    }

    // ============================================================================
    // Getters / Setters
    // ============================================================================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public String getYearsExperience() {
        return yearsExperience;
    }

    public void setYearsExperience(String yearsExperience) {
        this.yearsExperience = yearsExperience;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public Boolean getVerified() {
        return verified;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    // ============================================================================
    // UTILITY METHODS
    // ============================================================================

    @Override
    public String toString() {
        return "LawyerProfile{" +
                "licenseNumber='" + licenseNumber + '\'' +
                ", specialization='" + specialization + '\'' +
                ", yearsExperience='" + yearsExperience + '\'' +
                ", verified=" + verified +
                '}';
    }
}