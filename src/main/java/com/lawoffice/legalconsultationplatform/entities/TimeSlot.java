package com.lawoffice.legalconsultationplatform.entities;
import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * TimeSlot - represents a specific time block a lawyer can offer for appointments. This entity defines
 * the start and end times, its availability, associated lawyer, and includes built-in
 * validation for time constraints and duration.
 */
@Entity
@Table(name = "time_slots")
public class TimeSlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lawyer_id", nullable = false)
    private User lawyer; // The lawyer offering this time slot

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    @Column(name = "is_available", nullable = false)
    private Boolean available;

    @Column(length = 500)
    private String notes;

    @Column(name = "created_date", nullable = false)
    private LocalDateTime createdDate;

    @OneToOne(mappedBy = "timeSlot", fetch = FetchType.LAZY)
    private Appointment appointment;

    // ============================================================================
    // CONSTRUCTORS
    // ============================================================================

    public TimeSlot() {
        this.createdDate = LocalDateTime.now();
        this.available = true;
    }

    public TimeSlot(User lawyer, LocalDateTime startTime, LocalDateTime endTime) {
        this();
        this.lawyer = lawyer;
        this.startTime = startTime;
        this.endTime = endTime;
        validateTimeSlot();
    }

    public TimeSlot(User lawyer, LocalDateTime startTime, LocalDateTime endTime, String notes) {
        this(lawyer, startTime, endTime);
        this.notes = notes;
    }

    // ============================================================================
    // BUSINESS METHODS
    // ============================================================================

    /**
     * Checks if the time slot is available for booking.
     */
    public boolean isAvailable() {
        return Boolean.TRUE.equals(this.available) &&
                this.startTime.isAfter(LocalDateTime.now()) &&
                this.appointment == null;
    }

    /**
     * Validates the time slot constraints.
     */
    private void validateTimeSlot() {
        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException("Start time and end time cannot be null");
        }

        if (startTime.isAfter(endTime) || startTime.isEqual(endTime)) {
            throw new IllegalArgumentException("Start time must be before end time");
        }

        if (startTime.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Start time must be in the future");
        }

        if (getDurationMinutes() < 15) {
            throw new IllegalArgumentException("Time slot must be at least 15 minutes long");
        }

        if (getDurationMinutes() > 480) {
            throw new IllegalArgumentException("Time slot cannot be longer than 8 hours");
        }
    }

    // ============================================================================
    // Getters / Setters
    // ============================================================================

    /**
     * Gets the duration in minutes.
     */
    public long getDurationMinutes() {
        if (startTime == null || endTime == null) {
            return 0;
        }
        return java.time.Duration.between(startTime, endTime).toMinutes();
    }

    // ============================================================================
    // APPOINTMENT RELATIONSHIP METHODS
    // ============================================================================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getLawyer() {
        return lawyer;
    }

    public void setLawyer(User lawyer) {
        this.lawyer = lawyer;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public Boolean getAvailable() {
        return available;
    }

    public void setAvailable(Boolean available) {
        this.available = available;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    public Appointment getAppointment() {
        return appointment;
    }

    public void setAppointment(Appointment appointment) {
        this.appointment = appointment;
        if (appointment != null && appointment.getTimeSlot() != this) {
            appointment.setTimeSlot(this);
        }
    }

    /**
     * Checks if the time slot has an appointment.
     */
    public boolean hasAppointment() {
        return this.appointment != null;
    }

    // ============================================================================
    // VALIDATION METHODS
    // ============================================================================


    @Override
    public String toString() {
        return "TimeSlot{" +
                "id=" + id +
                ", lawyer=" + (lawyer != null ? lawyer.getEmail() : "null") +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", available=" + available +
                ", hasAppointment=" + hasAppointment() +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TimeSlot timeSlot = (TimeSlot) o;
        return id != null && id.equals(timeSlot.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}