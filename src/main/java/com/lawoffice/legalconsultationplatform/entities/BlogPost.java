package com.lawoffice.legalconsultationplatform.entities;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity representing a blog post written by lawyers.
 * Contains the blog content, metadata, and relationships with annotations.
 */
@Entity
@Table(name = "blog_posts")
public class BlogPost {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false)
    @Lob
    private String content;

    @Column(nullable = false, length = 500)
    private String summary;

    @Column(nullable = false, length = 50)
    private String category;

    @Column(nullable = false)
    private Boolean published;

    @Column(name = "publish_date")
    private LocalDateTime publishDate;

    @Column(name = "last_modified")
    private LocalDateTime lastModified;

    @Column(name = "created_date", nullable = false)
    private LocalDateTime createdDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @OneToMany(mappedBy = "blogPost", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<BlogAnnotation> annotations = new ArrayList<>();

    // ============================================================================
    // CONSTRUCTORS
    // ============================================================================
    public BlogPost() {
        this.published = false;
        this.createdDate = LocalDateTime.now();
        this.lastModified = LocalDateTime.now();
    }

    public BlogPost(String title, String content, String summary, String category, User author) {
        this.title = title;
        this.content = content;
        this.summary = summary;
        this.category = category;
        this.author = author;
        this.published = false;
        this.createdDate = LocalDateTime.now();
        this.lastModified = LocalDateTime.now();
    }

    // ============================================================================
    // BUSINESS METHODS
    // ============================================================================

    /**
     * Publishes the blog post, making it visible to the public.
     */
    public void publish() {
        if (Boolean.TRUE.equals(this.published)) {
            throw new IllegalStateException("Blog post is already published");
        }

        this.published = true;
        this.publishDate = LocalDateTime.now();
        this.lastModified = LocalDateTime.now();
    }

    //add getters/setters manually
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Boolean getPublished() {
        return published;
    }

    public void setPublished(Boolean published) {
        this.published = published;
    }

    public LocalDateTime getPublishDate() {
        return publishDate;
    }

    public void setPublishDate(LocalDateTime publishDate) {
        this.publishDate = publishDate;
    }

    public void setLastModified(LocalDateTime lastModified) {
        this.lastModified = lastModified;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    public User getAuthor() {
        return author;
    }

    public void setAuthor(User author) {
        this.author = author;
    }

    public List<BlogAnnotation> getAnnotations() {
        return annotations;
    }

    public void setAnnotations(List<BlogAnnotation> annotations) {
        this.annotations = annotations;
    }

    // ============================================================================
    // LIFECYCLE CALLBACKS
    // ============================================================================

    /**
     * Ensures timestamps are set before persisting to database.
     */
    @PrePersist
    protected void onCreate() {
        if (this.createdDate == null) {
            this.createdDate = LocalDateTime.now();
        }
        if (this.lastModified == null) {
            this.lastModified = LocalDateTime.now();
        }
    }

    /**
     * Updates last modified timestamp before updating entity.
     */
    @PreUpdate
    protected void onUpdate() {
        this.lastModified = LocalDateTime.now();
    }

    // ============================================================================
    // UTILITY METHODS
    // ============================================================================

    @Override
    public String toString() {
        return "BlogPost{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", category='" + category + '\'' +
                ", author=" + (author != null ? author.getEmail() : "null") +
                ", published=" + published +
                ", createdDate=" + createdDate +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BlogPost blogPost = (BlogPost) o;
        return id != null && id.equals(blogPost.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}