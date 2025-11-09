package com.lawoffice.legalconsultationplatform.controllers;

import com.lawoffice.legalconsultationplatform.entities.Appointment;
import com.lawoffice.legalconsultationplatform.entities.TimeSlot;
import com.lawoffice.legalconsultationplatform.entities.User;
import com.lawoffice.legalconsultationplatform.services.AppointmentService;
import com.lawoffice.legalconsultationplatform.services.UserService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Appointment controller - manage appointment requests, approvals, time slots
 */
@Controller
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final UserService userService;

    public AppointmentController(AppointmentService appointmentService, UserService userService) {
        this.appointmentService = appointmentService;
        this.userService = userService;
    }

    // ============================================================================
    // CLIENT ENDPOINTS
    // ============================================================================

    /**
     * Show available time slots for booking.
     */
    @GetMapping("/available")
    public String showAvailableAppointments(Model model, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        List<TimeSlot> availableSlots = appointmentService.getAvailableTimeSlots();

        model.addAttribute("availableSlots", availableSlots);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("isAuthenticated", currentUser != null);
        model.addAttribute("canBook", currentUser != null && currentUser.isClient());

        return "appointment/available";
    }

    /**
     * Show booking form for specific time slot.
     */
    @GetMapping("/book/{timeSlotId}")
    public String showBookingForm(@PathVariable Long timeSlotId, Model model, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        if (currentUser == null || !currentUser.isClient()) {
            return "redirect:/login";
        }

        Optional<TimeSlot> timeSlotOpt = appointmentService.getTimeSlotById(timeSlotId);
        if (timeSlotOpt.isEmpty()) {
            return "redirect:/appointments/available";
        }

        TimeSlot timeSlot = timeSlotOpt.get();
        model.addAttribute("timeSlot", timeSlot);
        model.addAttribute("currentUser", currentUser);

        return "appointment/book";
    }

    /**
     * Process appointment booking.
     */
    @PostMapping("/book/{timeSlotId}")
    public String bookAppointment(
            @PathVariable Long timeSlotId,
            @RequestParam String description,
            @RequestParam(required = false) String urgencyLevel,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        User currentUser = getCurrentUser(authentication);

        if (currentUser == null || !currentUser.isClient()) {
            return "redirect:/login";
        }

        try {
            appointmentService.bookAppointment(currentUser, timeSlotId, description);
            redirectAttributes.addFlashAttribute("success", "Appointment booked successfully! Please wait for lawyer approval.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/profile";
    }

    /**
     * Show client's appointments - redirects to dashboard.
     */
    @GetMapping("/my")
    public String showMyAppointments(Model model, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        if (currentUser == null || !currentUser.isClient()) {
            return "redirect:/login";
        }

        // Redirect to client dashboard which shows appointments
        return "redirect:/profile";
    }

    /**
     * Cancel appointment.
     */
    @PostMapping("/cancel/{appointmentId}")
    public String cancelAppointment(
            @PathVariable Long appointmentId,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        User currentUser = getCurrentUser(authentication);

        if (currentUser == null || !currentUser.isClient()) {
            return "redirect:/login";
        }

        try {
            appointmentService.cancelAppointment(appointmentId, currentUser);
            redirectAttributes.addFlashAttribute("success", "Appointment cancelled successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/profile";
    }

    // ============================================================================
    // LAWYER ENDPOINTS
    // ============================================================================

    /**
     * Show lawyer's appointment management dashboard.
     */
    @GetMapping("/manage")
    public String showManagementDashboard(Model model, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        if (currentUser == null || !currentUser.isLawyer()) {
            return "redirect:/login";
        }

        List<Appointment> pendingAppointments = appointmentService.getPendingAppointments(currentUser);
        List<Appointment> upcomingAppointments = appointmentService.getApprovedAppointments(currentUser);
        List<TimeSlot> timeSlots = appointmentService.getLawyerTimeSlots(currentUser);

        model.addAttribute("pendingAppointments", pendingAppointments);
        model.addAttribute("upcomingAppointments", upcomingAppointments);
        model.addAttribute("timeSlots", timeSlots);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("isAuthenticated", true);

        return "appointment/manage";
    }

    /**
     * Create new time slot.
     */
    @PostMapping("/create-slot")
    public String createTimeSlot(
            @RequestParam String startDateTime,
            @RequestParam String endDateTime,
            @RequestParam(required = false) String notes,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        User currentUser = getCurrentUser(authentication);

        if (currentUser == null || !currentUser.isLawyer()) {
            return "redirect:/login";
        }

        try {
            LocalDateTime start = LocalDateTime.parse(startDateTime, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));
            LocalDateTime end = LocalDateTime.parse(endDateTime, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));

            appointmentService.createTimeSlot(currentUser, start, end, notes);
            redirectAttributes.addFlashAttribute("success", "Time slot created successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/appointments/manage";
    }

    /**
     * Delete time slot.
     */
    @PostMapping("/delete-slot/{timeSlotId}")
    public String deleteTimeSlot(
            @PathVariable Long timeSlotId,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        User currentUser = getCurrentUser(authentication);

        if (currentUser == null || !currentUser.isLawyer()) {
            return "redirect:/login";
        }

        try {
            appointmentService.deleteTimeSlot(timeSlotId, currentUser);
            redirectAttributes.addFlashAttribute("success", "Time slot deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/appointments/manage";
    }

    /**
     * Approve appointment.
     */
    @PostMapping("/approve/{appointmentId}")
    public String approveAppointment(
            @PathVariable Long appointmentId,
            @RequestParam(required = false) String lawyerNotes,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        User currentUser = getCurrentUser(authentication);

        if (currentUser == null || !currentUser.isLawyer()) {
            return "redirect:/login";
        }

        try {
            appointmentService.approveAppointment(appointmentId, currentUser, lawyerNotes);
            redirectAttributes.addFlashAttribute("success", "Appointment approved successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/appointments/manage";
    }

    /**
     * Reject appointment.
     */
    @PostMapping("/reject/{appointmentId}")
    public String rejectAppointment(
            @PathVariable Long appointmentId,
            @RequestParam String lawyerNotes,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        User currentUser = getCurrentUser(authentication);

        if (currentUser == null || !currentUser.isLawyer()) {
            return "redirect:/login";
        }

        try {
            appointmentService.rejectAppointment(appointmentId, currentUser, lawyerNotes);
            redirectAttributes.addFlashAttribute("success", "Appointment rejected.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/appointments/manage";
    }

    // ============================================================================
    // UTILITY METHODS
    // ============================================================================

    /**
     * Get current authenticated user.
     */
    private User getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated() ||
                authentication.getName().equals("anonymousUser")) {
            return null;
        }

        String email = authentication.getName();
        return userService.findByEmail(email).orElse(null);
    }
}