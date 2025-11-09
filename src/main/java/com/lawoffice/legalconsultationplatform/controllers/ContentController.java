package com.lawoffice.legalconsultationplatform.controllers;

import com.lawoffice.legalconsultationplatform.entities.BlogPost;
import com.lawoffice.legalconsultationplatform.entities.Question;
import com.lawoffice.legalconsultationplatform.entities.User;
import com.lawoffice.legalconsultationplatform.services.BlogPostService;
import com.lawoffice.legalconsultationplatform.services.QuestionService;
import com.lawoffice.legalconsultationplatform.services.UserService;
import com.lawoffice.legalconsultationplatform.security.ContentValidationUtil;

import com.lawoffice.legalconsultationplatform.exceptions.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;

/**
 * Content controller handles all content-related operations including questions and blog posts.
 */
@Controller
@RequestMapping("/content")
public class ContentController {

    private static final Logger logger = LoggerFactory.getLogger(ContentController.class);

    @Autowired
    private BlogPostService blogPostService;

    @Autowired
    private QuestionService questionService;

    @Autowired
    private UserService userService;

    /**
     * Shows the content feed - public access with proper authentication handling.
     * This is the main page for viewing all Q&A and blog content.
     */
    @GetMapping("/feed")
    public String showContentFeed(Model model, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        List<BlogPost> blogPosts = blogPostService.getPublishedBlogPosts(0, 10);
        List<Question> questions = questionService.getAllQuestions(0, 10);

        logger.info("Feed loading - Found {} blog posts and {} questions",
                blogPosts != null ? blogPosts.size() : 0,
                questions != null ? questions.size() : 0);

        // Log question details for debugging
        if (questions != null && !questions.isEmpty()) {
            for (Question q : questions) {
                logger.debug("Question ID: {}, Title: {}, Author: {}",
                        q.getId(), q.getTitle(),
                        q.getAuthor() != null ? q.getAuthor().getEmail() : "null");
            }
        }

        // Add to model - pass collections directly, not wrapped in contentFeed
        model.addAttribute("blogPosts", blogPosts);
        model.addAttribute("questions", questions);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("isAuthenticated", currentUser != null);

        // Add user-specific data
        if (currentUser != null) {
            if (currentUser.isClient()) {
                model.addAttribute("remainingQuestions",
                        questionService.getRemainingQuestionsForUser(currentUser));
                model.addAttribute("canPostQuestions", true);
                model.addAttribute("canPostBlogs", false);
            } else if (currentUser.isLawyer()) {
                model.addAttribute("remainingQuestions", 0);
                model.addAttribute("canPostQuestions", false);
                model.addAttribute("canPostBlogs", true);
            }
        } else {
            model.addAttribute("remainingQuestions", 0);
            model.addAttribute("canPostQuestions", false);
            model.addAttribute("canPostBlogs", false);
        }

        return "content/feed";
    }

    /**
     * Shows question form with proper validation and user context.
     */
    @GetMapping("/ask-question")
    public String showQuestionForm(Authentication authentication, Model model) {
        User currentUser = getCurrentUser(authentication);

        if (currentUser == null) {
            return "redirect:/login";
        }

        if (!currentUser.isClient()) {
            throw new UnauthorizedException("Only clients can ask questions");
        }

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("remainingQuestions",
                questionService.getRemainingQuestionsForUser(currentUser));

        return "content/ask-question";
    }

    /**
     * Processes question submission with shared validation.
     */
    @PostMapping("/ask-question")
    public String submitQuestion(
            @RequestParam String title,
            @RequestParam String content,
            @RequestParam String category,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        User currentUser = getCurrentUser(authentication);

        if (currentUser == null) {
            return "redirect:/login";
        }

        // Basic validation
        if (title == null || title.trim().length() < 10) {
            redirectAttributes.addFlashAttribute("error",
                    "Title must be at least 10 characters long");
            return "redirect:/content/ask-question";
        }

        if (content == null || content.trim().length() < 50) {
            redirectAttributes.addFlashAttribute("error",
                    "Question must be at least 50 characters long");
            return "redirect:/content/ask-question";
        }

        questionService.submitQuestion(title.trim(), content.trim(), category, currentUser);

        redirectAttributes.addFlashAttribute("success",
                "Question submitted successfully!");
        return "redirect:/content/feed";
    }

    /**
     * Shows blog creation form with proper authorization.
     */
    @GetMapping("/create-blog")
    public String showBlogCreationForm(Authentication authentication, Model model) {
        logger.info("Showing blog creation form");

        User currentUser = getCurrentUser(authentication);

        if (currentUser == null) {
            logger.warn("Unauthenticated user trying to access blog creation");
            return "redirect:/login";
        }

        if (!currentUser.isLawyer()) {
            throw new UnauthorizedException("Only lawyers can create blog posts");
        }

        model.addAttribute("currentUser", currentUser);
        return "content/create-blog";
    }

    /**
     * Processes blog creation with improved error handling and validation.
     * Creates and immediately publishes the blog post if validation passes.
     *
     * @param title Blog post title
     * @param content Blog post content
     * @param summary Blog post summary
     * @param category Blog post category
     * @param authentication Current user authentication
     * @param redirectAttributes For success/error messages
     * @return Redirect to feed on success, back to form on error
     */
    @PostMapping("/create-blog")
    public String createBlogPost(
            @RequestParam String title,
            @RequestParam String content,
            @RequestParam String summary,
            @RequestParam String category,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        User currentUser = getCurrentUser(authentication);

        if (currentUser == null || !currentUser.isLawyer()) {
            logger.warn("Unauthorized blog creation attempt by user: {}",
                    currentUser != null ? currentUser.getEmail() : "anonymous");
            throw new UnauthorizedException("Only lawyers can create blog posts");
        }

        try {
            // Validate input using shared validation utility
            ContentValidationUtil.validateBlogInput(title, content, summary, category);

            logger.info("Creating blog post '{}' by lawyer: {}", title, currentUser.getEmail());

            // Create and publish the blog post
            BlogPost blogPost = blogPostService.createAndPublishBlogPost(
                    title.trim(), content.trim(), summary.trim(), category, currentUser);

            if (blogPost == null) {
                logger.error("BlogPost creation returned null for user: {}", currentUser.getEmail());
                throw new IllegalStateException("Failed to create blog post - service returned null");
            }

            logger.info("Successfully created blog post with ID: {} by user: {}",
                    blogPost.getId(), currentUser.getEmail());

            redirectAttributes.addFlashAttribute("success",
                    "Blog post '" + title + "' published successfully!");

            return "redirect:/content/feed";

        } catch (IllegalArgumentException e) {
            logger.warn("Blog validation failed for user {}: {}", currentUser.getEmail(), e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());

            // Preserve form data
            redirectAttributes.addFlashAttribute("title", title);
            redirectAttributes.addFlashAttribute("content", content);
            redirectAttributes.addFlashAttribute("summary", summary);
            redirectAttributes.addFlashAttribute("category", category);

            return "redirect:/content/create-blog";

        } catch (Exception e) {
            logger.error("Unexpected error during blog creation for user {}: {}",
                    currentUser.getEmail(), e.getMessage(), e);

            redirectAttributes.addFlashAttribute("error",
                    "An unexpected error occurred while creating your blog post. Please try again.");

            // Preserve form data
            redirectAttributes.addFlashAttribute("title", title);
            redirectAttributes.addFlashAttribute("content", content);
            redirectAttributes.addFlashAttribute("summary", summary);
            redirectAttributes.addFlashAttribute("category", category);

            return "redirect:/content/create-blog";
        }
    }

    /**
     * Handles blog post annotations with proper authorization.
     */
    @PostMapping("/annotate-blog/{blogPostId}")
    @ResponseBody
    public String annotateBlogPost(
            @PathVariable Long blogPostId,
            @RequestParam boolean helpful,
            Authentication authentication) {

        User currentUser = getCurrentUser(authentication);

        if (currentUser == null) {
            return "error:Must be logged in";
        }

        if (!currentUser.isClient()) {
            return "error:Only clients can provide feedback";
        }

        try {
            blogPostService.annotateBlogPost(blogPostId, helpful, currentUser);
            BlogPostService.AnnotationCounts counts =
                    blogPostService.getAnnotationCounts(blogPostId);

            return "success:" + counts.helpfulCount() + "," + counts.notHelpfulCount();
        } catch (Exception e) {
            return "error:" + e.getMessage();
        }
    }

    /**
     * Handles question answering with proper authorization.
     */
    @PostMapping("/answer-question/{questionId}")
    public String answerQuestion(
            @PathVariable Long questionId,
            @RequestParam String response,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        User currentUser = getCurrentUser(authentication);

        if (currentUser == null || !currentUser.isLawyer()) {
            throw new UnauthorizedException("Only lawyers can answer questions");
        }

        if (response == null || response.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Response cannot be empty");
            return "redirect:/content/feed";
        }

        questionService.answerQuestion(questionId, response.trim(), currentUser);

        redirectAttributes.addFlashAttribute("success", "Question answered successfully!");
        return "redirect:/content/feed";
    }

    /**
     * Gets current authenticated user with proper error handling.
     */
    private User getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }

        String email = authentication.getName();
        if (email == null || email.equals("anonymousUser")) {
            return null;
        }

        return userService.findByEmail(email).orElse(null);
    }

}