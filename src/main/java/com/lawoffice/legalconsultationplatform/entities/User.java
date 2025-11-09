package com.lawoffice.legalconsultationplatform.entities;

import com.lawoffice.legalconsultationplatform.entities.enums.UserRole;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * User entity representing both clients and lawyers in the system.
 * Uses single table inheritance with discriminator column for role-based differentiation.
 */
@Entity
@Table(name = "users")
public class User {

    // Getters and Setters
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;

    @Column(nullable = false)
    private LocalDateTime registrationDate;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private LawyerProfile lawyerProfile;

    @OneToMany(mappedBy = "author", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Question> questions = new ArrayList<>();

    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Appointment> clientAppointments = new ArrayList<>();

    @OneToMany(mappedBy = "lawyer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<TimeSlot> lawyerTimeSlots = new ArrayList<>();

    @OneToMany(mappedBy = "author", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<BlogPost> blogPosts = new ArrayList<>();

    // ============================================================================
    // CONSTRUCTORS
    // ============================================================================

    public User() {
        this.registrationDate = LocalDateTime.now();
    }

    public User(String email, String firstName, String lastName, String password, UserRole role) {
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.password = password;
        this.role = role;
        this.registrationDate = LocalDateTime.now();
    }

    // ============================================================================
    // BUSINESS METHODS
    // ============================================================================

    /**
     * Checks if the user has a client role.
     * @return true if user is a client, false otherwise
     */
    public boolean isClient() {
        return UserRole.CLIENT.equals(this.role);
    }

    /**
     * Checks if the user has a lawyer role.
     * @return true if user is a lawyer, false otherwise
     */
    public boolean isLawyer() {
        return UserRole.LAWYER.equals(this.role);
    }

    /**
     * Gets the user's full name.
     * @return concatenated first and last name
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Gets a display string for the user's identity.
     * @return role name or "User" if role is null
     */
    public String getIdentityDisplay() {
        return role != null ? role.name() : "User";
    }

    // ============================================================================
    // GETTERS AND SETTERS
    // ============================================================================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public LocalDateTime getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(LocalDateTime registrationDate) {
        this.registrationDate = registrationDate;
    }

    public LawyerProfile getLawyerProfile() {
        return lawyerProfile;
    }

    public void setLawyerProfile(LawyerProfile lawyerProfile) {
        this.lawyerProfile = lawyerProfile;
        if (lawyerProfile != null && lawyerProfile.getUser() != this) {
            lawyerProfile.setUser(this);
        }
    }

    public List<Question> getQuestions() {
        return questions;
    }

    public void setQuestions(List<Question> questions) {
        this.questions = questions;
    }

    public List<Appointment> getClientAppointments() {
        return clientAppointments;
    }

    public void setClientAppointments(List<Appointment> clientAppointments) {
        this.clientAppointments = clientAppointments;
    }

    public List<TimeSlot> getLawyerTimeSlots() {
        return lawyerTimeSlots;
    }

    public void setLawyerTimeSlots(List<TimeSlot> lawyerTimeSlots) {
        this.lawyerTimeSlots = lawyerTimeSlots;
    }

    public List<BlogPost> getBlogPosts() {
        return blogPosts;
    }

    public void setBlogPosts(List<BlogPost> blogPosts) {
        this.blogPosts = blogPosts;
    }

    /**
     * Gets the role name as a string.
     * @return role name or empty string if role is null
     */
    public String getRoleName() {
        return this.role != null ? this.role.name() : "";
    }

    // ============================================================================
    // UTILITY METHODS
    // ============================================================================

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", email='" + email + '\'' +
                ", fullName='" + getFullName() + '\'' +
                ", role=" + role +
                ", registrationDate=" + registrationDate +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return id != null && id.equals(user.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}