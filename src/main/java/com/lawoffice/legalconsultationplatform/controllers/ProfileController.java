package com.lawoffice.legalconsultationplatform.controllers;

import com.lawoffice.legalconsultationplatform.entities.LawyerProfile;
import com.lawoffice.legalconsultationplatform.entities.User;
import com.lawoffice.legalconsultationplatform.services.UserService;
import com.lawoffice.legalconsultationplatform.services.QuestionService;
import com.lawoffice.legalconsultationplatform.services.BlogPostService;
import com.lawoffice.legalconsultationplatform.services.AppointmentService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Optional;

/**
 * Handles all user profile-related requests, directing authenticated users to their specific client or lawyer dashboards
 * and managing the display of personalized data like questions, blog posts, and appointments.
 */
@Controller
@RequestMapping("/profile")
public class ProfileController {

    private static final Logger logger = LoggerFactory.getLogger(ProfileController.class);

    private final UserService userService;
    private final QuestionService questionService;
    private final BlogPostService blogPostService;
    private final AppointmentService appointmentService;

    public ProfileController(UserService userService,
                             QuestionService questionService,
                             BlogPostService blogPostService,
                             AppointmentService appointmentService) {
        this.userService = userService;
        this.questionService = questionService;
        this.blogPostService = blogPostService;
        this.appointmentService = appointmentService;
    }

    /**
     * Main profile dashboard - redirects based on user role.
     */
    @GetMapping
    public String showProfile(Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            logger.warn("Unauthenticated access to profile");
            return "redirect:/login";
        }

        try {
            String email = authentication.getName();
            if ("anonymousUser".equals(email)) {
                return "redirect:/login";
            }

            Optional<User> userOpt = userService.findByEmail(email);

            if (userOpt.isEmpty()) {
                logger.error("User not found: {}", email);
                return "redirect:/login";
            }

            User user = userOpt.get();

            if (user.isLawyer()) {
                return "redirect:/profile/lawyer";
            } else {
                return "redirect:/profile/client";
            }

        } catch (Exception e) {
            logger.error("Error in profile redirect", e);
            return "redirect:/";
        }
    }

    /**
     * Client profile dashboard with safe defaults.
     */
    @GetMapping("/client")
    public String showClientProfile(Authentication authentication, Model model) {

        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        try {
            String email = authentication.getName();
            Optional<User> userOpt = userService.findByEmail(email);

            if (userOpt.isEmpty()) {
                logger.error("User not found in client dashboard: {}", email);
                return "redirect:/login";
            }

            User currentUser = userOpt.get();

            // Verify user is a client
            if (!currentUser.isClient()) {
                logger.warn("Non-client accessing client dashboard: {}", email);
                return "redirect:/login";
            }

            // Add user first (always needed)
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("isAuthenticated", true);

            // Add safe defaults for all required attributes
            model.addAttribute("myQuestions", Collections.emptyList());
            model.addAttribute("myAppointments", Collections.emptyList());
            model.addAttribute("upcomingAppointments", Collections.emptyList());
            model.addAttribute("availableTimeSlots", Collections.emptyList());
            model.addAttribute("remainingQuestions", 2);
            model.addAttribute("canPostQuestions", true);
            model.addAttribute("totalQuestions", 0);
            model.addAttribute("upcomingAppointmentsCount", 0);
            model.addAttribute("totalAppointments", 0);
            model.addAttribute("availableSlotsCount", 0);

            // Try to load real data (with individual error handling)
            try {
                var questions = questionService.getQuestionsByUser(currentUser);
                model.addAttribute("myQuestions", questions != null ? questions : Collections.emptyList());
                model.addAttribute("totalQuestions", questions != null ? questions.size() : 0);

                int remaining = questionService.getRemainingQuestionsForUser(currentUser);
                model.addAttribute("remainingQuestions", remaining);
                model.addAttribute("canPostQuestions", questionService.canUserPostQuestion(currentUser));
            } catch (Exception e) {
                logger.error("Error loading question data", e);
            }

            try {
                var appointments = appointmentService.getClientAppointments(currentUser);
                var upcoming = appointmentService.getClientUpcomingAppointments(currentUser);
                var available = appointmentService.getAvailableTimeSlots();

                model.addAttribute("myAppointments", appointments != null ? appointments : Collections.emptyList());
                model.addAttribute("upcomingAppointments", upcoming != null ? upcoming : Collections.emptyList());
                model.addAttribute("availableTimeSlots", available != null ? available : Collections.emptyList());
                model.addAttribute("totalAppointments", appointments != null ? appointments.size() : 0);
                model.addAttribute("upcomingAppointmentsCount", upcoming != null ? upcoming.size() : 0);
                model.addAttribute("availableSlotsCount", available != null ? available.size() : 0);
            } catch (Exception e) {
                logger.error("Error loading appointment data", e);
            }

            return "profile/client-dashboard";

        } catch (Exception e) {
            logger.error("Critical error in client dashboard", e);
            return "redirect:/error";
        }
    }

    /**
     * Lawyer profile dashboard with safe defaults.
     */
    @GetMapping("/lawyer")
    public String showLawyerProfile(Authentication authentication, Model model) {

        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        try {
            String email = authentication.getName();
            Optional<User> userOpt = userService.findByEmail(email);

            if (userOpt.isEmpty()) {
                logger.error("User not found in lawyer dashboard: {}", email);
                return "redirect:/login";
            }

            User currentUser = userOpt.get();

            // Verify user is a lawyer
            if (!currentUser.isLawyer()) {
                logger.warn("Non-lawyer accessing lawyer dashboard: {}", email);
                return "redirect:/profile/client";
            }

            // Add user first
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("isAuthenticated", true);

            LawyerProfile lawyerProfile = currentUser.getLawyerProfile();
            model.addAttribute("userProfile", lawyerProfile);

            // Add safe defaults
            model.addAttribute("blogPosts", Collections.emptyList());
            model.addAttribute("unansweredQuestions", Collections.emptyList());
            model.addAttribute("totalBlogPosts", 0);
            model.addAttribute("unansweredQuestionsCount", 0);

            // Try to load real data
            try {
                var blogPosts = blogPostService.getBlogPostsByAuthor(currentUser);
                model.addAttribute("blogPosts", blogPosts != null ? blogPosts : Collections.emptyList());
                model.addAttribute("totalBlogPosts", blogPosts != null ? blogPosts.size() : 0);
            } catch (Exception e) {
                logger.error("Error loading blog data", e);
            }
            try {
                var unansweredQuestions = questionService.getUnansweredQuestions();
                model.addAttribute("unansweredQuestions", unansweredQuestions != null ? unansweredQuestions : Collections.emptyList());
                model.addAttribute("unansweredQuestionsCount", unansweredQuestions != null ? unansweredQuestions.size() : 0);
            } catch (Exception e) {
                logger.error("Error loading question data", e);
            }

            return "profile/lawyer-dashboard";

        } catch (Exception e) {
            logger.error("Critical error in lawyer dashboard", e);
            return "redirect:/";
        }
    }

    /**
     * Admin section for lawyers.
     */
    @GetMapping("/admin")
    public String showAdminSection(Authentication authentication, Model model) {

        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        try {
            String email = authentication.getName();
            Optional<User> userOpt = userService.findByEmail(email);

            if (userOpt.isEmpty() || !userOpt.get().isLawyer()) {
                return "redirect:/";
            }

            User currentUser = userOpt.get();
            model.addAttribute("currentUser", currentUser);

            // Safe defaults
            model.addAttribute("totalQuestions", 0);
            model.addAttribute("unansweredQuestions", 0);
            model.addAttribute("totalBlogPosts", 0);
            model.addAttribute("recentQuestions", Collections.emptyList());

            // Try to load real data
            try {
                var allQuestions = questionService.getAllQuestions(0, Integer.MAX_VALUE);
                var unansweredQuestions = questionService.getUnansweredQuestions();
                var allBlogPosts = blogPostService.getPublishedBlogPosts(0, Integer.MAX_VALUE);
                var recentQuestions = questionService.getAllQuestions(0, 5);

                model.addAttribute("totalQuestions", allQuestions != null ? allQuestions.size() : 0);
                model.addAttribute("unansweredQuestions", unansweredQuestions != null ? unansweredQuestions.size() : 0);
                model.addAttribute("totalBlogPosts", allBlogPosts != null ? allBlogPosts.size() : 0);
                model.addAttribute("recentQuestions", recentQuestions != null ? recentQuestions : Collections.emptyList());
            } catch (Exception e) {
                logger.error("Error loading admin data", e);
            }

            return "profile/admin-section";

        } catch (Exception e) {
            logger.error("Critical error in admin section", e);
            return "redirect:/error";
        }
    }
}