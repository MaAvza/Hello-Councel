package com.lawoffice.legalconsultationplatform.repositories;

import com.lawoffice.legalconsultationplatform.entities.BlogPost;
import com.lawoffice.legalconsultationplatform.entities.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BlogPostRepository extends JpaRepository<BlogPost, Long> {

    /**
     * Finds all published blog posts.
     */
    List<BlogPost> findByPublishedTrue();

    /**
     * Finds published blog posts with pagination.
     */
    Page<BlogPost> findByPublishedTrue(Pageable pageable);

    /**
     * Finds published blog posts by category.
     */
    List<BlogPost> findByPublishedTrueAndCategory(String category);

    /**
     * Finds blog posts by author.
     */
    List<BlogPost> findByAuthor(User author);

    /**
     * Finds draft (unpublished) blog posts by author.
     */
    List<BlogPost> findByAuthorAndPublishedFalse(User author);

    /**
     * Finds distinct categories for filtering/dropdown purposes.
     */
    @Query("SELECT DISTINCT bp.category FROM BlogPost bp WHERE bp.published = true AND bp.category IS NOT NULL ORDER BY bp.category")
    List<String> findDistinctPublishedCategories();

    /**
     * Finds all distinct categories (including unpublished posts).
     */
    @Query("SELECT DISTINCT bp.category FROM BlogPost bp WHERE bp.category IS NOT NULL ORDER BY bp.category")
    List<String> findDistinctCategories();

}