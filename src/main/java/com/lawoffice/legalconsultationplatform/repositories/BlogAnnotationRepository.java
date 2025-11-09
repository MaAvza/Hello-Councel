package com.lawoffice.legalconsultationplatform.repositories;

import com.lawoffice.legalconsultationplatform.entities.BlogAnnotation;
import com.lawoffice.legalconsultationplatform.entities.BlogPost;
import com.lawoffice.legalconsultationplatform.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for managing blog post annotations (helpful/not helpful feedback).
 */
@Repository
public interface BlogAnnotationRepository extends JpaRepository<BlogAnnotation, Long> {

    /**
     * Finds annotation by blog post and user.
     * Used to check if user already annotated a post and to update existing annotations.
     */
    Optional<BlogAnnotation> findByBlogPostAndUser(BlogPost blogPost, User user);

    /**
     * Counts helpful annotations for a specific blog post.
     */
    @Query("SELECT COUNT(ba) FROM BlogAnnotation ba WHERE ba.blogPost.id = :blogPostId AND ba.helpful = true")
    long countByBlogPostIdAndHelpfulTrue(@Param("blogPostId") Long blogPostId);

    /**
     * Counts not helpful annotations for a specific blog post.
     */
    @Query("SELECT COUNT(ba) FROM BlogAnnotation ba WHERE ba.blogPost.id = :blogPostId AND ba.helpful = false")
    long countByBlogPostIdAndHelpfulFalse(@Param("blogPostId") Long blogPostId);

}