package com.lawoffice.legalconsultationplatform.services;

import com.lawoffice.legalconsultationplatform.entities.Appointment;
import com.lawoffice.legalconsultationplatform.entities.TimeSlot;
import com.lawoffice.legalconsultationplatform.entities.User;
import com.lawoffice.legalconsultationplatform.entities.enums.AppointmentStatusType;
import com.lawoffice.legalconsultationplatform.exceptions.NotFoundException;
import com.lawoffice.legalconsultationplatform.exceptions.UnauthorizedException;
import com.lawoffice.legalconsultationplatform.exceptions.ValidationException;
import com.lawoffice.legalconsultationplatform.repositories.AppointmentRepository;
import com.lawoffice.legalconsultationplatform.repositories.TimeSlotRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service for managing appointments and time slots.
 * Handles the complete appointment lifecycle from slot creation to consultation completion.
 */
@Service
@Transactional
public class AppointmentService {

    private static final Logger logger = LoggerFactory.getLogger(AppointmentService.class);

    private final AppointmentRepository appointmentRepository;
    private final TimeSlotRepository timeSlotRepository;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              TimeSlotRepository timeSlotRepository) {
        this.appointmentRepository = appointmentRepository;
        this.timeSlotRepository = timeSlotRepository;
    }

    // ============================================================================
    // TIME SLOT OPERATIONS
    // ============================================================================

    /**
     * Creates a new available time slot for lawyer consultations.
     * Validates timing constraints and checks for conflicts.
     *
     * @param lawyer The lawyer creating the time slot
     * @param startTime Start time of the slot
     * @param endTime End time of the slot
     * @param notes Optional notes about the slot
     * @return Created time slot
     * @throws ValidationException if timing is invalid or conflicts exist
     * @throws UnauthorizedException if user is not a lawyer
     */
    public TimeSlot createTimeSlot(User lawyer, LocalDateTime startTime, LocalDateTime endTime, String notes) {
        validateLawyerRole(lawyer);
        validateTimeSlotTiming(startTime, endTime);

        // Check for conflicts with existing time slots
        if (timeSlotRepository.hasConflictingTimeSlotForNew(lawyer, startTime, endTime)) {
            throw new ValidationException("Time slot conflicts with existing time slot");
        }

        TimeSlot timeSlot = new TimeSlot(lawyer, startTime, endTime, notes);
        TimeSlot savedSlot = timeSlotRepository.save(timeSlot);

        logger.info("Created time slot {} for lawyer {}", savedSlot.getId(), lawyer.getEmail());
        return savedSlot;
    }

    /**
     * Retrieves all available time slots for client booking.
     * Only returns future slots that are marked as available.
     *
     * @return List of available time slots ordered by start time
     */
    public List<TimeSlot> getAvailableTimeSlots() {
        return timeSlotRepository.findByAvailableTrueAndStartTimeAfterOrderByStartTime(LocalDateTime.now());
    }

    /**
     * Retrieves all time slots for a specific lawyer.
     * Used for lawyer's appointment management dashboard.
     *
     * @param lawyer The lawyer whose time slots to retrieve
     * @return List of lawyer's time slots ordered by start time descending
     * @throws UnauthorizedException if user is not a lawyer
     */
    public List<TimeSlot> getLawyerTimeSlots(User lawyer) {
        validateLawyerRole(lawyer);
        return timeSlotRepository.findByLawyerOrderByStartTimeDesc(lawyer);
    }

    /**
     * Retrieves a specific time slot by ID.
     *
     * @param id Time slot ID
     * @return Optional containing the time slot if found
     */
    public Optional<TimeSlot> getTimeSlotById(Long id) {
        return timeSlotRepository.findById(id);
    }

    /**
     * Deletes a lawyer's time slot if it has no associated appointment.
     *
     * @param timeSlotId ID of the time slot to delete
     * @param lawyer The lawyer requesting deletion
     * @throws NotFoundException if time slot not found
     * @throws UnauthorizedException if user is not the slot owner
     * @throws ValidationException if slot has an existing appointment
     */
    public void deleteTimeSlot(Long timeSlotId, User lawyer) {
        validateLawyerRole(lawyer);

        TimeSlot timeSlot = timeSlotRepository.findById(timeSlotId)
                .orElseThrow(() -> new NotFoundException("Time slot not found"));

        if (!timeSlot.getLawyer().equals(lawyer)) {
            throw new UnauthorizedException("You can only delete your own time slots");
        }

        if (timeSlot.hasAppointment()) {
            throw new ValidationException("Cannot delete time slot with existing appointment");
        }

        timeSlotRepository.delete(timeSlot);
        logger.info("Deleted time slot {} for lawyer {}", timeSlotId, lawyer.getEmail());
    }

    // ============================================================================
    // APPOINTMENT BOOKING OPERATIONS
    // ============================================================================

    /**
     * Books an appointment for a client in a specific time slot.
     * Creates a pending appointment that requires lawyer approval.
     *
     * @param client The client booking the appointment
     * @param timeSlotId ID of the desired time slot
     * @param description Description of the legal matter
     * @return Created appointment in pending status
     * @throws ValidationException if slot unavailable or duplicate booking
     * @throws UnauthorizedException if user is not a client
     * @throws NotFoundException if time slot not found
     */
    @Transactional
    public Appointment bookAppointment(User client, Long timeSlotId, String description) {
        validateClientRole(client);
        validateDescription(description);

        TimeSlot timeSlot = timeSlotRepository.findById(timeSlotId)
                .orElseThrow(() -> new NotFoundException("Time slot not found"));

        if (!timeSlot.isAvailable()) {
            throw new ValidationException("Time slot is not available for booking");
        }

        // Check for duplicate pending appointment
        if (appointmentRepository.existsByClientAndTimeSlotAndStatus(client, timeSlot, AppointmentStatusType.PENDING)) {
            throw new ValidationException("You already have a pending appointment for this time slot");
        }

        Appointment appointment = new Appointment(client, timeSlot, description);

        // Establish bidirectional relationship
        timeSlot.setAppointment(appointment);

        // Save both entities
        Appointment savedAppointment = appointmentRepository.save(appointment);
        timeSlotRepository.save(timeSlot);

        logger.info("Booked appointment {} for client {} in time slot {}",
                savedAppointment.getId(), client.getEmail(), timeSlotId);

        return savedAppointment;
    }

    /**
     * Cancels a client's appointment.
     * Removes the appointment and makes the time slot available again.
     *
     * @param appointmentId ID of appointment to cancel
     * @param client The client canceling the appointment
     * @throws NotFoundException if appointment not found
     * @throws UnauthorizedException if user is not the appointment owner
     */
    @Transactional
    public void cancelAppointment(Long appointmentId, User client) {
        validateClientRole(client);

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new NotFoundException("Appointment not found"));

        if (!appointment.getClient().equals(client)) {
            throw new UnauthorizedException("You can only cancel your own appointments");
        }

        // Make time slot available again
        TimeSlot timeSlot = appointment.getTimeSlot();
        if (timeSlot != null) {
            timeSlot.setAvailable(true);
            timeSlot.setAppointment(null);
            timeSlotRepository.save(timeSlot);
        }

        appointmentRepository.delete(appointment);
        logger.info("Cancelled appointment {} for client {}", appointmentId, client.getEmail());
    }

    // ============================================================================
    // APPOINTMENT MANAGEMENT OPERATIONS
    // ============================================================================

    /**
     * Lawyer approves a pending appointment.
     * Marks the time slot as unavailable and rejects other pending appointments for the same slot.
     *
     * @param appointmentId ID of appointment to approve
     * @param lawyer The lawyer approving the appointment
     * @param lawyerNotes Optional notes for the client
     * @return Approved appointment
     * @throws NotFoundException if appointment not found
     * @throws UnauthorizedException if lawyer doesn't own the time slot
     */
    @Transactional
    public Appointment approveAppointment(Long appointmentId, User lawyer, String lawyerNotes) {
        validateLawyerRole(lawyer);

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new NotFoundException("Appointment not found"));

        if (!appointment.getLawyer().equals(lawyer)) {
            throw new UnauthorizedException("You can only manage appointments for your time slots");
        }

        if (appointment.getStatus() != AppointmentStatusType.PENDING) {
            throw new ValidationException("Only pending appointments can be approved");
        }

        // Mark time slot as unavailable
        TimeSlot timeSlot = appointment.getTimeSlot();
        timeSlot.setAvailable(false);
        timeSlotRepository.save(timeSlot);

        // Reject other pending appointments for this time slot
        List<Appointment> otherPendingAppointments = appointmentRepository
                .findByTimeSlotAndStatusAndIdNot(timeSlot, appointmentId);

        for (Appointment other : otherPendingAppointments) {
            other.reject("Appointment rejected - time slot approved for another client");
            appointmentRepository.save(other);
        }

        // Approve the selected appointment
        appointment.approve(lawyerNotes);
        Appointment savedAppointment = appointmentRepository.save(appointment);

        logger.info("Appointment {} approved by lawyer {}", appointmentId, lawyer.getEmail());
        return savedAppointment;
    }

    /**
     * Lawyer rejects a pending appointment with a reason.
     *
     * @param appointmentId ID of appointment to reject
     * @param lawyer The lawyer rejecting the appointment
     * @param rejectionReason Required reason for rejection
     * @return Rejected appointment
     * @throws ValidationException if rejection reason is empty
     * @throws NotFoundException if appointment not found
     * @throws UnauthorizedException if lawyer doesn't own the time slot
     */
    @Transactional
    public Appointment rejectAppointment(Long appointmentId, User lawyer, String rejectionReason) {
        validateLawyerRole(lawyer);

        if (rejectionReason == null || rejectionReason.trim().isEmpty()) {
            throw new ValidationException("Rejection reason is required");
        }

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new NotFoundException("Appointment not found"));

        if (!appointment.getLawyer().equals(lawyer)) {
            throw new UnauthorizedException("You can only manage appointments for your time slots");
        }

        if (appointment.getStatus() != AppointmentStatusType.PENDING) {
            throw new ValidationException("Only pending appointments can be rejected");
        }

        appointment.reject(rejectionReason);
        Appointment savedAppointment = appointmentRepository.save(appointment);

        logger.info("Appointment {} rejected by lawyer {}", appointmentId, lawyer.getEmail());
        return savedAppointment;
    }

    // ============================================================================
    // QUERY OPERATIONS
    // ============================================================================

    /**
     * Retrieves all appointments for a specific client.
     *
     * @param client The client whose appointments to retrieve
     * @return List of client's appointments ordered by creation date descending
     * @throws UnauthorizedException if user is not a client
     */
    public List<Appointment> getClientAppointments(User client) {
        validateClientRole(client);
        return appointmentRepository.findByClientOrderByRequestDateDesc(client);
    }

    /**
     * Retrieves upcoming approved appointments for a client.
     *
     * @param client The client whose upcoming appointments to retrieve
     * @return List of future approved appointments
     * @throws UnauthorizedException if user is not a client
     */
    public List<Appointment> getClientUpcomingAppointments(User client) {
        validateClientRole(client);
        return appointmentRepository.findUpcomingApprovedAppointments(client, LocalDateTime.now());
    }

    /**
     * Retrieves pending appointments awaiting lawyer approval.
     *
     * @param lawyer The lawyer whose pending appointments to retrieve
     * @return List of pending appointments ordered by request date
     * @throws UnauthorizedException if user is not a lawyer
     */
    public List<Appointment> getPendingAppointments(User lawyer) {
        validateLawyerRole(lawyer);
        return appointmentRepository.findPendingByLawyer(lawyer);
    }

    /**
     * Retrieves approved appointments for a lawyer.
     *
     * @param lawyer The lawyer whose approved appointments to retrieve
     * @return List of approved appointments ordered by time slot start time
     * @throws UnauthorizedException if user is not a lawyer
     */
    public List<Appointment> getApprovedAppointments(User lawyer) {
        validateLawyerRole(lawyer);
        return appointmentRepository.findApprovedByLawyer(lawyer);
    }

    // ============================================================================
    // VALIDATION METHODS
    // ============================================================================

    /**
     * Validates that the user has lawyer role.
     *
     * @param user User to validate
     * @throws UnauthorizedException if user is not a lawyer
     */
    private void validateLawyerRole(User user) {
        if (user == null || !user.isLawyer()) {
            throw new UnauthorizedException("Only lawyers can perform this action");
        }
    }

    /**
     * Validates that the user has client role.
     *
     * @param user User to validate
     * @throws UnauthorizedException if user is not a client
     */
    private void validateClientRole(User user) {
        if (user == null || !user.isClient()) {
            throw new UnauthorizedException("Only clients can perform this action");
        }
    }

    /**
     * Validates time slot timing constraints.
     *
     * @param startTime Start time to validate
     * @param endTime End time to validate
     * @throws ValidationException if timing is invalid
     */
    private void validateTimeSlotTiming(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null || endTime == null) {
            throw new ValidationException("Start time and end time are required");
        }

        if (startTime.isBefore(LocalDateTime.now())) {
            throw new ValidationException("Start time must be in the future");
        }

        if (endTime.isBefore(startTime)) {
            throw new ValidationException("End time must be after start time");
        }

        if (startTime.isEqual(endTime)) {
            throw new ValidationException("Start time and end time cannot be the same");
        }
    }

    /**
     * Validates appointment description requirements.
     *
     * @param description Description to validate
     * @throws ValidationException if description is invalid
     */
    private void validateDescription(String description) {
        if (description == null || description.trim().isEmpty()) {
            throw new ValidationException("Appointment description is required");
        }

        if (description.trim().length() > 1000) {
            throw new ValidationException("Description cannot exceed 1000 characters");
        }
    }
}