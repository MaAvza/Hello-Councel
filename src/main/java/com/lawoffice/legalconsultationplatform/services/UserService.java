package com.lawoffice.legalconsultationplatform.services;

import com.lawoffice.legalconsultationplatform.entities.User;
import com.lawoffice.legalconsultationplatform.entities.LawyerProfile;
import com.lawoffice.legalconsultationplatform.entities.enums.UserRole;
import com.lawoffice.legalconsultationplatform.exceptions.ValidationException;
import com.lawoffice.legalconsultationplatform.repositories.LawyerProfileRepository;
import com.lawoffice.legalconsultationplatform.repositories.UserRepository;
import com.lawoffice.legalconsultationplatform.security.CustomUserPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Service for managing users with comprehensive validation using existing custom exceptions.
 * Updated to work with concrete User entity instead of inheritance.
 */
@Service
@Transactional
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final LawyerProfileRepository lawyerProfileRepository;

    public UserService(UserRepository userRepository,
                       LawyerProfileRepository lawyerProfileRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.lawyerProfileRepository = lawyerProfileRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Spring Security UserDetailsService implementation.
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));

        return new CustomUserPrincipal(user);
    }

    /**
     * Registers a new client user with comprehensive validation.
     */
    public User registerClient(String firstName, String lastName, String email, String password) {
        validateBasicInput(firstName, lastName, email, password);

        if (userRepository.existsByEmail(email)) {
            throw new ValidationException("Email already registered");
        }

        User newUser = new User(email, firstName, lastName,
                passwordEncoder.encode(password), UserRole.CLIENT);

        return userRepository.save(newUser);
    }

    /**
     * Registers a new lawyer user with comprehensive validation.
     */
    public User registerLawyer(String firstName, String lastName, String email, String password,
                               String licenseNumber, String specialization,
                               String yearsExperience, String bio) {

        validateBasicInput(firstName, lastName, email, password);

        if (userRepository.existsByEmail(email)) {
            throw new ValidationException("Email already registered");
        }

        if (licenseNumber == null || licenseNumber.trim().isEmpty()) {
            throw new ValidationException("License number is required for lawyers");
        }

        // Validate license format using LawyerProfile's validation
        LawyerProfile tempProfile = new LawyerProfile();
        tempProfile.setLicenseNumber(licenseNumber);
        if (!tempProfile.isValidLicenseFormat()) {
            throw new ValidationException("License number must be in format STATE-YYYY-NNNNN");
        }

        if (lawyerProfileRepository.existsByLicenseNumber(licenseNumber)) {
            throw new ValidationException("License number already registered");
        }

        // Create user first
        User newUser = new User(email, firstName, lastName,
                passwordEncoder.encode(password), UserRole.LAWYER);

        // Create and save LawyerProfile
        LawyerProfile profile = new LawyerProfile(newUser, licenseNumber,
                specialization, yearsExperience, bio);

        // Link the profile to the user
        newUser.setLawyerProfile(profile);

        // Save the updated user with the profile link
        return userRepository.save(newUser);
    }

    /**
     * Validates basic user input that applies to both clients and lawyers.
     */
    private void validateBasicInput(String firstName, String lastName, String email, String password) {
        if (firstName == null || firstName.trim().isEmpty()) {
            throw new ValidationException("First name is required");
        }
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new ValidationException("Last name is required");
        }
        if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new ValidationException("Valid email is required");
        }
        if (password == null || password.length() < 6) {
            throw new ValidationException("Password must be at least 6 characters");
        }
        if (userRepository.existsByEmail(email.trim())){
            throw new ValidationException("Email already registered");
        }
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }
}