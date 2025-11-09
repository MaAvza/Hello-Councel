package com.lawoffice.legalconsultationplatform.entities;

import com.lawoffice.legalconsultationplatform.entities.enums.AppointmentStatusType;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "appointments")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private User client;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "time_slot_id", nullable = false)
    private TimeSlot timeSlot;

    @Column(nullable = false, length = 1000)
    private String description;
//
    @Column(name = "request_date", nullable = false)
    private LocalDateTime requestDate;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private AppointmentStatusType status;

    @Column(name = "lawyer_notes", length = 1000)
    private String lawyerNotes;

    @Column(name = "status_change_date")
    private LocalDateTime statusChangeDate;


    // ============================================================================
    // CONSTRUCTORS
    // ============================================================================

    public Appointment() {
        this.requestDate = LocalDateTime.now();
        this.createdAt = LocalDateTime.now();
        this.status = AppointmentStatusType.PENDING;
        this.statusChangeDate = LocalDateTime.now();
    }

    public Appointment(User client, TimeSlot timeSlot, String description) {
        this();
        this.client = client;
        this.timeSlot = timeSlot;
        this.description = description;
    }

    // ============================================================================
    // BUSINESS METHODS
    // ============================================================================

    /**
     * Updates the appointment status and tracks the change date.
     */
    public void updateStatus(AppointmentStatusType newStatus) {
        this.status = newStatus;
        this.statusChangeDate = LocalDateTime.now();
    }

    /**
     * Approves the appointment with optional notes.
     */
    public void approve(String notes) {
        updateStatus(AppointmentStatusType.APPROVED);
        this.approvedAt = LocalDateTime.now();
        if (notes != null && !notes.trim().isEmpty()) {
            this.lawyerNotes = notes;
        }
    }

    /**
     * Rejects the appointment with required reason.
     */
    public void reject(String reason) {
        updateStatus(AppointmentStatusType.REJECTED);
        this.lawyerNotes = reason;
    }

    // ============================================================================
    // UTILITY METHODS
    // ============================================================================

    /**
     * Gets the lawyer from the time slot.
     */
    public User getLawyer() {
        return timeSlot != null ? timeSlot.getLawyer() : null;
    }

    /**
     * Gets appointment start time from time slot.
     */
    public LocalDateTime getAppointmentStartTime() {
        return timeSlot != null ? timeSlot.getStartTime() : null;
    }

    /**
     * Gets appointment end time from time slot.
     */
    public LocalDateTime getAppointmentEndTime() {
        return timeSlot != null ? timeSlot.getEndTime() : null;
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

    public User getClient() {
        return client;
    }

    public void setClient(User client) {
        this.client = client;
    }

    public TimeSlot getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(TimeSlot timeSlot) {
        this.timeSlot = timeSlot;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(LocalDateTime requestDate) {
        this.requestDate = requestDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getApprovedAt() {
        return approvedAt;
    }

    public void setApprovedAt(LocalDateTime approvedAt) {
        this.approvedAt = approvedAt;
    }

    public AppointmentStatusType getStatus() {
        return status;
    }

    public void setStatus(AppointmentStatusType status) {
        this.status = status;
    }

    public String getLawyerNotes() {
        return lawyerNotes;
    }

    public void setLawyerNotes(String lawyerNotes) {
        this.lawyerNotes = lawyerNotes;
    }

    public LocalDateTime getStatusChangeDate() {
        return statusChangeDate;
    }

    public void setStatusChangeDate(LocalDateTime statusChangeDate) {
        this.statusChangeDate = statusChangeDate;
    }

    // ============================================================================
    // LIFECYCLE CALLBACKS
    // ============================================================================

    /**
     * Ensures createdAt is set before persisting to database.
     */
    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.requestDate == null) {
            this.requestDate = LocalDateTime.now();
        }
    }

    @Override
    public String toString() {
        return "Appointment{" +
                "id=" + id +
                ", client=" + (client != null ? client.getEmail() : "null") +
                ", timeSlot=" + (timeSlot != null ? timeSlot.getId() : "null") +
                ", status=" + status +
                ", requestDate=" + requestDate +
                '}';
    }
}