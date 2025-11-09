package com.lawoffice.legalconsultationplatform.controllers;
import com.lawoffice.legalconsultationplatform.exceptions.FieldValidationException;
import com.lawoffice.legalconsultationplatform.exceptions.ValidationException;
import com.lawoffice.legalconsultationplatform.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

/**
 * Authentication controller - manages user authentication flows, including displaying and processing user registration
 * and login forms. Handles the creation of new client and lawyer accounts, validates user input, and provides feedback
 * on registration success or errors, redirecting users appropriately after successful operations.
 */
@Controller
public class AuthenticationController {

    @Autowired
    private UserService userService;

    @GetMapping({"/", "/home"})
    public String home(Model model, Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            userService.findByEmail(authentication.getName()).ifPresent(user -> {
                model.addAttribute("currentUser", user);
                model.addAttribute("isAuthenticated", true);
            });
        } else {
            model.addAttribute("isAuthenticated", false);
        }
        return "index";
    }

    /**
     * Displays the registration form.
     */
    @GetMapping("/register")
    public String showRegistrationForm(Model model, Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated() &&
                !authentication.getName().equals("anonymousUser")) {
            userService.findByEmail(authentication.getName()).ifPresent(user -> {
                model.addAttribute("currentUser", user);
                model.addAttribute("isAuthenticated", true);
            });
        } else {
            model.addAttribute("isAuthenticated", false);
        }
        return "register";
    }

    /**
     * Processes user registration
     */
    @PostMapping("/register")
    public String registerUser(
            @RequestParam Map<String, String> allParams,
            Model model,
            RedirectAttributes redirectAttributes) {

        // Extract specific parameters
        String firstName = allParams.get("firstName");
        String lastName = allParams.get("lastName");
        String email = allParams.get("email");
        String password = allParams.get("password");
        String role = allParams.get("role");
        String licenseNumber = allParams.get("licenseNumber");
        String specialization = allParams.get("specialization");
        String yearsExperience = allParams.get("yearsExperience");
        String bio = allParams.get("bio");

        Map<String, String> formData = new HashMap<>(allParams);
        Map<String, String> fieldErrors = new HashMap<>();

        try {
            if ("CLIENT".equals(role)) {
                userService.registerClient(firstName, lastName, email, password);
                redirectAttributes.addFlashAttribute("success",
                        "Registration successful! Welcome to HelloCounsel, " + firstName + "! You can now login.");
            } else if ("LAWYER".equals(role)) {
                userService.registerLawyer(firstName, lastName, email, password,
                        licenseNumber, specialization, yearsExperience, bio);
                redirectAttributes.addFlashAttribute("success",
                        "Lawyer registration successful! Welcome to HelloCounsel, " + firstName + "! You can now login.");
            } else {
                throw new ValidationException("Please select a valid role (Client or Lawyer).");
            }

            return "redirect:/login";

        } catch (FieldValidationException e) {
            fieldErrors.put(e.getFieldName(), e.getMessage());
            if (e.shouldClearField()) {
                formData.put(e.getFieldName(), ""); // clear only problematic field
            }

            model.addAttribute("fieldErrors", fieldErrors);
            model.addAttribute("formData", formData);
            return "register";

        } catch (Exception e) {
            String errorMessage = e.getMessage();
            mapGeneralErrorToField(errorMessage, fieldErrors, formData);

            model.addAttribute("fieldErrors", fieldErrors);
            model.addAttribute("formData", formData);
            return "register";
        }
    }

    /**
     * Displays the login form.
     */
    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }

    /**
     * Maps general error messages to specific fields when possible
     */
    private void mapGeneralErrorToField(String errorMessage, Map<String, String> fieldErrors, Map<String, String> formData) {
        String lowerMessage = errorMessage.toLowerCase();

        if (lowerMessage.contains("email") || lowerMessage.contains("@")) {
            fieldErrors.put("email", errorMessage);
            formData.put("email", "");
        } else if (lowerMessage.contains("license")) {
            fieldErrors.put("licenseNumber", errorMessage);
            formData.put("licenseNumber", "");
        } else if (lowerMessage.contains("password")) {
            fieldErrors.put("password", errorMessage);
            formData.put("password", "");
        } else if (lowerMessage.contains("first name")) {
            fieldErrors.put("firstName", errorMessage);
            formData.put("firstName", "");
        } else if (lowerMessage.contains("last name")) {
            fieldErrors.put("lastName", errorMessage);
            formData.put("lastName", "");
        } else if (lowerMessage.contains("role")) {
            fieldErrors.put("role", errorMessage);
        } else {
            fieldErrors.put("general", errorMessage);
        }
    }
}