package com.lawoffice.legalconsultationplatform.security;

/**
 * Utility class for content validation to avoid code duplication.
 * Contains shared validation logic for questions and blog posts.
 */
public class ContentValidationUtil {

    /**
     * Validates question input parameters.
     *
     * @param title Question title
     * @param content Question content
     * @param category Question category
     * @throws IllegalArgumentException if validation fails
     */
    public static void validateQuestionInput(String title, String content, String category) {
        if (title == null || title.trim().length() < 10) {
            throw new IllegalArgumentException("Title must be at least 10 characters long");
        }

        if (content == null || content.trim().length() < 50) {
            throw new IllegalArgumentException("Question content must be at least 50 characters long");
        }

        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Please select a category");
        }
    }

    /**
     * Validates blog input parameters.
     *
     * @param title Blog post title
     * @param content Blog post content
     * @param summary Blog post summary
     * @param category Blog post category
     * @throws IllegalArgumentException if validation fails
     */
    public static void validateBlogInput(String title, String content, String summary, String category) {
        if (title == null || title.trim().length() < 10) {
            throw new IllegalArgumentException("Title must be at least 10 characters long");
        }

        if (content == null || content.trim().length() < 200) {
            throw new IllegalArgumentException("Blog content must be at least 200 characters long");
        }

        if (summary == null || summary.trim().isEmpty()) {
            throw new IllegalArgumentException("Summary is required");
        }

        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Please select a category");
        }
    }

    /**
     * Validates common title requirements.
     *
     * @param title Title to validate
     * @param minLength Minimum required length
     * @param fieldName Name of the field for error messages
     * @throws IllegalArgumentException if validation fails
     */
    public static void validateTitle(String title, int minLength, String fieldName) {
        if (title == null || title.trim().length() < minLength) {
            throw new IllegalArgumentException(fieldName + " must be at least " + minLength + " characters long");
        }
    }

    /**
     * Validates content requirements.
     *
     * @param content Content to validate
     * @param minLength Minimum required length
     * @param fieldName Name of the field for error messages
     * @throws IllegalArgumentException if validation fails
     */
    public static void validateContent(String content, int minLength, String fieldName) {
        if (content == null || content.trim().length() < minLength) {
            throw new IllegalArgumentException(fieldName + " must be at least " + minLength + " characters long");
        }
    }

    /**
     * Validates required field is not empty.
     *
     * @param value Value to validate
     * @param fieldName Name of the field for error messages
     * @throws IllegalArgumentException if validation fails
     */
    public static void validateRequired(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
    }
}