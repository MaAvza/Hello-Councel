package com.lawoffice.legalconsultationplatform.repositories;

import com.lawoffice.legalconsultationplatform.entities.Appointment;
import com.lawoffice.legalconsultationplatform.entities.TimeSlot;
import com.lawoffice.legalconsultationplatform.entities.User;
import com.lawoffice.legalconsultationplatform.entities.enums.AppointmentStatusType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for managing appointments between clients and lawyers.
 * Provides queries for appointment retrieval, status filtering, and conflict checking.
 */
@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    /**
     * Find appointments by client ordered by creation date.
     * @param client The client whose appointments to find
     * @return List of appointments ordered by creation date descending
     */
    List<Appointment> findByClientOrderByCreatedAtDesc(User client);

    /**
     * Find appointments by client ordered by creation date.
     * Fixed: Changed from createdAt to requestDate which exists in Appointment entity.
     * @param client The client whose appointments to find
     * @return List of appointments ordered by request date descending
     */
    List<Appointment> findByClientOrderByRequestDateDesc(User client);

    /**
     * Find pending appointments for a lawyer.
     * @param lawyer The lawyer whose pending appointments to find
     * @return List of pending appointments ordered by request date ascending
     */
    @Query("SELECT a FROM Appointment a WHERE a.timeSlot.lawyer = :lawyer AND a.status = 'PENDING' ORDER BY a.requestDate ASC")
    List<Appointment> findPendingByLawyer(@Param("lawyer") User lawyer);

    /**
     * Find approved appointments for a lawyer.
     * @param lawyer The lawyer whose approved appointments to find
     * @return List of approved appointments ordered by time slot start time ascending
     */
    @Query("SELECT a FROM Appointment a WHERE a.timeSlot.lawyer = :lawyer AND a.status = 'APPROVED' ORDER BY a.timeSlot.startTime ASC")
    List<Appointment> findApprovedByLawyer(@Param("lawyer") User lawyer);

    /**
     * Check if client already has pending appointment for specific time slot.
     * @param client The client to check
     * @param timeSlot The time slot to check
     * @param status The appointment status to check
     * @return true if appointment exists, false otherwise
     */
    boolean existsByClientAndTimeSlotAndStatus(User client, TimeSlot timeSlot, AppointmentStatusType status);

    /**
     * Find other pending appointments for the same time slot (excluding current appointment).
     * @param timeSlot The time slot to check
     * @param appointmentId The appointment ID to exclude
     * @return List of other pending appointments for the same time slot
     */
    @Query("SELECT a FROM Appointment a WHERE a.timeSlot = :timeSlot AND a.status = 'PENDING' AND a.id != :appointmentId")
    List<Appointment> findByTimeSlotAndStatusAndIdNot(@Param("timeSlot") TimeSlot timeSlot, @Param("appointmentId") Long appointmentId);

    /**
     * Find upcoming approved appointments for client.
     * @param client The client whose upcoming appointments to find
     * @param now The current date/time
     * @return List of upcoming approved appointments ordered by time slot start time
     */
    @Query("SELECT a FROM Appointment a WHERE a.client = :client AND a.status = 'APPROVED' AND a.timeSlot.startTime > :now ORDER BY a.timeSlot.startTime ASC")
    List<Appointment> findUpcomingApprovedAppointments(@Param("client") User client, @Param("now") LocalDateTime now);

}