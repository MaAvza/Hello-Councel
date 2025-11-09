package com.lawoffice.legalconsultationplatform.services;

import com.lawoffice.legalconsultationplatform.entities.BlogAnnotation;
import com.lawoffice.legalconsultationplatform.entities.BlogPost;
import com.lawoffice.legalconsultationplatform.entities.User;
import com.lawoffice.legalconsultationplatform.repositories.BlogAnnotationRepository;
import com.lawoffice.legalconsultationplatform.repositories.BlogPostRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * This service encapsulates all business logic related to BlogPost entities and BlogAnnotation entities.
 * It manages the creation, publication, editing, deletion, and retrieval of blog posts, as well as the functionality
 * for users to annotate (mark as helpful/not helpful) blog posts.
 */
@Service
@Transactional
public class BlogPostService {

    @Autowired
    private BlogPostRepository blogPostRepository;

    @Autowired
    private BlogAnnotationRepository blogAnnotationRepository;


    /**
     * Publishes a blog post (makes it visible to public).
     */
    public BlogPost publishBlogPost(Long blogPostId, User lawyer) {
        if (!lawyer.isLawyer()) {
            throw new IllegalArgumentException("Only lawyers can publish blog posts");
        }

        Optional<BlogPost> blogPostOpt = blogPostRepository.findById(blogPostId);
        if (blogPostOpt.isEmpty()) {
            throw new IllegalArgumentException("Blog post not found");
        }

        BlogPost blogPost = blogPostOpt.get();
        blogPost.setPublished(true);
        if (blogPost.getPublishDate() == null) {
            blogPost.setPublishDate(LocalDateTime.now());
        }

        return blogPostRepository.save(blogPost);
    }

    /**
     * Updates an existing blog post.
     */
    public BlogPost updateBlogPost(Long blogPostId, String title, String content,
                                   String summary, String category, User lawyer) {
        if (!lawyer.isLawyer()) {
            throw new IllegalArgumentException("Only lawyers can update blog posts");
        }

        Optional<BlogPost> blogPostOpt = blogPostRepository.findById(blogPostId);
        if (!blogPostOpt.isPresent()) {
            throw new IllegalArgumentException("Blog post not found");
        }

        BlogPost blogPost = blogPostOpt.get();

        blogPost.setTitle(title);
        blogPost.setContent(content);
        blogPost.setSummary(summary);
        blogPost.setCategory(category);
        blogPost.setLastModified(LocalDateTime.now());

        return blogPostRepository.save(blogPost);
    }

    /**
     * Annotates a blog post as helpful or not helpful.
     * Only registered clients can annotate (not lawyers).
     */
    public BlogAnnotation annotateBlogPost(Long blogPostId, boolean helpful, User user) {
        if (user == null) {
            throw new IllegalArgumentException("User must be logged in to annotate blog posts");
        }

        // Only clients can annotate blog posts
        if (!user.isClient()) {
            throw new IllegalArgumentException("Only clients can provide feedback on blog posts");
        }

        Optional<BlogPost> blogPostOpt = blogPostRepository.findById(blogPostId);
        if (blogPostOpt.isEmpty()) {
            throw new IllegalArgumentException("Blog post not found");
        }

        BlogPost blogPost = blogPostOpt.get();

        // Check if user already annotated this post
        Optional<BlogAnnotation> existingAnnotation =
                blogAnnotationRepository.findByBlogPostAndUser(blogPost, user);

        if (existingAnnotation.isPresent()) {
            // Update existing annotation
            BlogAnnotation annotation = existingAnnotation.get();
            annotation.updateAnnotation(helpful);
            return blogAnnotationRepository.save(annotation);
        } else {
            // Create new annotation
            BlogAnnotation annotation = new BlogAnnotation(blogPost, user, helpful);
            return blogAnnotationRepository.save(annotation);
        }
    }

    /**
     * Creates and immediately publishes a blog post.
     */
    public BlogPost createAndPublishBlogPost(String title, String content, String summary,
                                             String category, User author) {
        if (!author.isLawyer()) {
            throw new IllegalArgumentException("Only lawyers can create blog posts");
        }

        BlogPost blogPost = new BlogPost(title, content, summary, category, author);
        blogPost.publish(); // Call publish before saving

        return blogPostRepository.save(blogPost);
    }

    /**
     * Gets annotation counts for a blog post.
     */
    public AnnotationCounts getAnnotationCounts(Long blogPostId) {
        long helpfulCount = blogAnnotationRepository.countByBlogPostIdAndHelpfulTrue(blogPostId);
        long notHelpfulCount = blogAnnotationRepository.countByBlogPostIdAndHelpfulFalse(blogPostId);

        return new AnnotationCounts(helpfulCount, notHelpfulCount);
    }

    /**
     * Gets user's annotation for a specific blog post (if any).
     */
    public Optional<BlogAnnotation> getUserAnnotation(Long blogPostId, User user) {
        if (user == null) {
            return Optional.empty();
        }

        Optional<BlogPost> blogPostOpt = blogPostRepository.findById(blogPostId);
        if (blogPostOpt.isEmpty()) {
            return Optional.empty();
        }

        return blogAnnotationRepository.findByBlogPostAndUser(blogPostOpt.get(), user);
    }

    /**
     * Gets all published blog posts for public viewing.
     */
    public List<BlogPost> getPublishedBlogPosts(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("publishDate").descending());
        return blogPostRepository.findByPublishedTrue(pageable).getContent();
    }

    /**
     * Gets blog posts by author.
     */
    public List<BlogPost> getBlogPostsByAuthor(User author) {
        return blogPostRepository.findByAuthor(author);
    }

    /**
         * Simple class to hold annotation counts.
         */
        public record AnnotationCounts(long helpfulCount, long notHelpfulCount) {
        public long getTotalCount() {
            return helpfulCount + notHelpfulCount;
        }

            public double getHelpfulPercentage() {
                long total = getTotalCount();
                return total > 0 ? (double) helpfulCount / total * 100 : 0;
            }
        }
}