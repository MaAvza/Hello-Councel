package com.lawoffice.legalconsultationplatform.entities;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity representing a user's annotation (helpful/not helpful) on a blog post.
 * Tracks user feedback on blog post quality and usefulness.
 */
@Entity
@Table(name = "blog_annotations",
        uniqueConstraints = @UniqueConstraint(columnNames = {"blog_post_id", "user_id"}))
public class BlogAnnotation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "blog_post_id", nullable = false)
    private BlogPost blogPost;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private Boolean helpful;

    @Column(name = "created_date", nullable = false)
    private LocalDateTime createdDate;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    // ============================================================================
    // CONSTRUCTORS
    // ============================================================================

    public BlogAnnotation() {
        this.createdDate = LocalDateTime.now();
        this.lastUpdated = LocalDateTime.now();
    }

    public BlogAnnotation(BlogPost blogPost, User user, boolean helpful) {
        this.blogPost = blogPost;
        this.user = user;
        this.helpful = helpful;
        this.createdDate = LocalDateTime.now();
        this.lastUpdated = LocalDateTime.now();
    }

    // ============================================================================
    // BUSINESS METHODS
    // ============================================================================

    /**
     * Updates the annotation value (helpful/not helpful).
     */
    public void update(boolean helpful) {
        this.helpful = helpful;
        this.lastUpdated = LocalDateTime.now();
    }

    /**
     * Updates the annotation with the same value as before (refresh timestamp).
     */
    public void updateAnnotation(boolean helpful) {
        update(helpful);
    }

    // ============================================================================
    // Getters / Setters
    // ============================================================================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    // ============================================================================
    // UTILITY METHODS
    // ============================================================================

    @Override
    public String toString() {
        return "BlogAnnotation{" +
                "id=" + id +
                ", blogPost=" + (blogPost != null ? blogPost.getId() : "null") +
                ", user=" + (user != null ? user.getEmail() : "null") +
                ", helpful=" + helpful +
                ", createdDate=" + createdDate +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BlogAnnotation that = (BlogAnnotation) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}