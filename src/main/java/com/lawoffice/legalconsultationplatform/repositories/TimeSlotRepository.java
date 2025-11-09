package com.lawoffice.legalconsultationplatform.repositories;

import com.lawoffice.legalconsultationplatform.entities.TimeSlot;
import com.lawoffice.legalconsultationplatform.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TimeSlotRepository extends JpaRepository<TimeSlot, Long> {

    // ============================================================================
    // BASIC QUERIES
    // ============================================================================

    /**
     * Find available time slots for public booking.
     */
    List<TimeSlot> findByAvailableTrueAndStartTimeAfterOrderByStartTime(LocalDateTime now);

    /**
     * Find all time slots by lawyer ordered by start time.
     */
    List<TimeSlot> findByLawyerOrderByStartTime(User lawyer);

    /**
     * Find lawyer's time slots ordered by start time descending.
     */
    List<TimeSlot> findByLawyerOrderByStartTimeDesc(User lawyer);

    /**
     * Find available time slots for a specific lawyer.
     */
    List<TimeSlot> findByLawyerAndAvailableTrueAndStartTimeAfterOrderByStartTime(User lawyer, LocalDateTime now);

    /**
     * Find future time slots for a lawyer.
     */
    List<TimeSlot> findByLawyerAndStartTimeAfterOrderByStartTime(User lawyer, LocalDateTime now);

    // ============================================================================
    // VALIDATION QUERIES (For simplified service)
    // ============================================================================

    /**
     * Check if lawyer has conflicting time slots.
     */
    @Query("SELECT COUNT(ts) > 0 FROM TimeSlot ts WHERE ts.lawyer = :lawyer AND " +
            "ts.id != :excludeId AND " +
            "((ts.startTime <= :startTime AND ts.endTime > :startTime) OR " +
            "(ts.startTime < :endTime AND ts.endTime >= :endTime) OR " +
            "(ts.startTime >= :startTime AND ts.endTime <= :endTime))")
    boolean hasConflictingTimeSlot(@Param("lawyer") User lawyer,
                                   @Param("startTime") LocalDateTime startTime,
                                   @Param("endTime") LocalDateTime endTime,
                                   @Param("excludeId") Long excludeId);

    /**
     * Check if lawyer has conflicting time slots (for new time slots).
     */
    @Query("SELECT COUNT(ts) > 0 FROM TimeSlot ts WHERE ts.lawyer = :lawyer AND " +
            "((ts.startTime <= :startTime AND ts.endTime > :startTime) OR " +
            "(ts.startTime < :endTime AND ts.endTime >= :endTime) OR " +
            "(ts.startTime >= :startTime AND ts.endTime <= :endTime))")
    boolean hasConflictingTimeSlotForNew(@Param("lawyer") User lawyer,
                                         @Param("startTime") LocalDateTime startTime,
                                         @Param("endTime") LocalDateTime endTime);

    /**
     * Find time slots that conflict with given time range.
     */
    @Query("SELECT ts FROM TimeSlot ts WHERE ts.lawyer = :lawyer AND " +
            "((ts.startTime <= :startTime AND ts.endTime > :startTime) OR " +
            "(ts.startTime < :endTime AND ts.endTime >= :endTime) OR " +
            "(ts.startTime >= :startTime AND ts.endTime <= :endTime))")
    List<TimeSlot> findConflictingTimeSlots(@Param("lawyer") User lawyer,
                                            @Param("startTime") LocalDateTime startTime,
                                            @Param("endTime") LocalDateTime endTime);

    // ============================================================================
    // SPECIALIZED QUERIES
    // ============================================================================

    /**
     * Find time slots in a date range.
     */
    @Query("SELECT ts FROM TimeSlot ts WHERE ts.startTime >= :startDate AND ts.endTime <= :endDate ORDER BY ts.startTime")
    List<TimeSlot> findTimeSlotsBetweenDates(@Param("startDate") LocalDateTime startDate,
                                             @Param("endDate") LocalDateTime endDate);

    /**
     * Find time slots for a specific day.
     */
    @Query("SELECT ts FROM TimeSlot ts WHERE ts.lawyer = :lawyer AND " +
            "DATE(ts.startTime) = DATE(:date) ORDER BY ts.startTime")
    List<TimeSlot> findByLawyerAndDate(@Param("lawyer") User lawyer, @Param("date") LocalDateTime date);

    /**
     * Find available time slots for a specific day.
     */
    @Query("SELECT ts FROM TimeSlot ts WHERE ts.available = true AND " +
            "DATE(ts.startTime) = DATE(:date) AND ts.startTime > :now ORDER BY ts.startTime")
    List<TimeSlot> findAvailableByDate(@Param("date") LocalDateTime date, @Param("now") LocalDateTime now);

    /**
     * Find time slots with appointments.
     */
    @Query("SELECT ts FROM TimeSlot ts WHERE ts.appointment IS NOT NULL ORDER BY ts.startTime")
    List<TimeSlot> findTimeSlotsWithAppointments();

    /**
     * Find time slots without appointments.
     */
    @Query("SELECT ts FROM TimeSlot ts WHERE ts.appointment IS NULL ORDER BY ts.startTime")
    List<TimeSlot> findTimeSlotsWithoutAppointments();

    // ============================================================================
    // STATISTICS QUERIES
    // ============================================================================

    /**
     * Count available time slots for a lawyer.
     */
    @Query("SELECT COUNT(ts) FROM TimeSlot ts WHERE ts.lawyer = :lawyer AND ts.available = true AND ts.startTime > :now")
    long countAvailableByLawyer(@Param("lawyer") User lawyer, @Param("now") LocalDateTime now);

    /**
     * Count booked time slots for a lawyer.
     */
    @Query("SELECT COUNT(ts) FROM TimeSlot ts WHERE ts.lawyer = :lawyer AND ts.appointment IS NOT NULL")
    long countBookedByLawyer(@Param("lawyer") User lawyer);

    /**
     * Count total time slots for a lawyer.
     */
    long countByLawyer(User lawyer);

    // ============================================================================
    // CLEANUP QUERIES
    // ============================================================================

    /**
     * Find past time slots without appointments (for cleanup).
     */
    @Query("SELECT ts FROM TimeSlot ts WHERE ts.endTime < :now AND ts.appointment IS NULL")
    List<TimeSlot> findPastTimeSlotsWithoutAppointments(@Param("now") LocalDateTime now);

    /**
     * Find time slots that can be deleted (past and no appointment).
     */
    @Query("SELECT ts FROM TimeSlot ts WHERE ts.lawyer = :lawyer AND ts.endTime < :now AND ts.appointment IS NULL")
    List<TimeSlot> findDeletableTimeSlots(@Param("lawyer") User lawyer, @Param("now") LocalDateTime now);

    // ============================================================================
    // SIMPLIFIED QUERIES
    // ============================================================================

    /**
     * Find lawyer's future time slots (simplified).
     */
    @Query("SELECT ts FROM TimeSlot ts WHERE ts.lawyer = :lawyer AND ts.startTime > :now ORDER BY ts.startTime")
    List<TimeSlot> findFutureByLawyer(@Param("lawyer") User lawyer, @Param("now") LocalDateTime now);

    /**
     * Find today's time slots for a lawyer.
     */
    @Query("SELECT ts FROM TimeSlot ts WHERE ts.lawyer = :lawyer AND " +
            "DATE(ts.startTime) = DATE(:today) ORDER BY ts.startTime")
    List<TimeSlot> findTodaysByLawyer(@Param("lawyer") User lawyer, @Param("today") LocalDateTime today);

    /**
     * Find this week's time slots for a lawyer.
     */
    @Query("SELECT ts FROM TimeSlot ts WHERE ts.lawyer = :lawyer AND " +
            "ts.startTime >= :weekStart AND ts.startTime <= :weekEnd ORDER BY ts.startTime")
    List<TimeSlot> findThisWeekByLawyer(@Param("lawyer") User lawyer,
                                        @Param("weekStart") LocalDateTime weekStart,
                                        @Param("weekEnd") LocalDateTime weekEnd);
}