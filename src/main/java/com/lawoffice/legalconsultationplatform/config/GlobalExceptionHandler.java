package com.lawoffice.legalconsultationplatform.config;

import com.lawoffice.legalconsultationplatform.exceptions.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpServletRequest;

/**
 * Global exception handler that ensures proper error handling
 * without causing redirect loops to error.html
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Handles all application exceptions
     * Each exception knows where to redirect and what error code to use
     */
    @ExceptionHandler(ValidationException.class)
    public String handleValidation(ValidationException ex,
                                   RedirectAttributes redirectAttributes,
                                   HttpServletRequest request) {
        logger.warn("Validation error: {}", ex.getMessage());
        redirectAttributes.addFlashAttribute("error", ex.getMessage());

        // For validation errors, try to redirect back to the form
        String referer = request.getHeader("Referer");
        if (referer != null && !referer.contains("/error")) {
            return "redirect:" + referer;
        }

        return "redirect:" + determineRedirectPath(request.getRequestURI());
    }

    @ExceptionHandler(NotFoundException.class)
    public String handleNotFound(NotFoundException ex,
                                 RedirectAttributes redirectAttributes,
                                 HttpServletRequest request) {
        logger.warn("Not found: {}", ex.getMessage());
        redirectAttributes.addFlashAttribute("error", ex.getMessage());
        return "redirect:" + determineRedirectPath(request.getRequestURI());
    }

    @ExceptionHandler(UnauthorizedException.class)
    public String handleUnauthorized(UnauthorizedException ex,
                                     RedirectAttributes redirectAttributes) {
        logger.warn("Unauthorized: {}", ex.getMessage());
        redirectAttributes.addFlashAttribute("error", ex.getMessage());
        return "redirect:/login";
    }

    /**
     * Handle runtime exceptions with smart routing
     */
    @ExceptionHandler(RuntimeException.class)
    public String handleUnexpectedError(RuntimeException ex,
                                        RedirectAttributes redirectAttributes,
                                        HttpServletRequest request) {

        // Log the full stack trace for debugging
        logger.error("Unexpected error in {}: {}", request.getRequestURI(), ex.getMessage(), ex);

        // If we're already on the error page, just return the error view to avoid loops
        if (request.getRequestURI().equals("/error")) {
            return "error";
        }

        // Provide generic user-friendly message
        redirectAttributes.addFlashAttribute("error",
                "An unexpected error occurred. Please try again.");

        return "redirect:" + determineRedirectPath(request.getRequestURI());
    }

    /**
     * Handle general exceptions
     */
    @ExceptionHandler(Exception.class)
    public String handleGeneralException(Exception ex,
                                         RedirectAttributes redirectAttributes,
                                         HttpServletRequest request) {
        logger.error("General exception in {}: {}", request.getRequestURI(), ex.getMessage(), ex);

        // If already on error page, return error view
        if (request.getRequestURI().equals("/error")) {
            return "error";
        }

        return "redirect:" + determineRedirectPath(request.getRequestURI());
    }

    /**
     * Determines appropriate redirect path based on request context
     * Avoids sending users to error.html inappropriately
     */
    private String determineRedirectPath(String requestPath) {
        if (requestPath == null) {
            return "/";
        }

        // Never redirect to /error to avoid loops
        if (requestPath.equals("/error")) {
            return "/";
        }

        // Content-related paths
        if (requestPath.startsWith("/content/")) {
            return "/content/feed";
        }
        // Profile-related paths
        else if (requestPath.startsWith("/profile")) {
            return "/profile";
        }
        // Appointment-related paths
        else if (requestPath.startsWith("/appointments/")) {
            return "/appointments/available";
        }
        // Authentication-related paths
        else if (requestPath.startsWith("/register")) {
            return "/register";
        } else if (requestPath.startsWith("/login")) {
            return "/login";
        }
        // Default fallback
        else {
            return "/";
        }
    }
}