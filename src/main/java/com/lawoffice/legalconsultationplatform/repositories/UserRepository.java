package com.lawoffice.legalconsultationplatform.repositories;

import com.lawoffice.legalconsultationplatform.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for User entity with support for embedded LawyerProfile.
 * Updated to work with concrete User entity instead of inheritance.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Finds user by email address (used for authentication).
     */
    Optional<User> findByEmail(String email);

    /**
     * Checks if email already exists (optimized for registration validation).
     */
    boolean existsByEmail(String email);

}