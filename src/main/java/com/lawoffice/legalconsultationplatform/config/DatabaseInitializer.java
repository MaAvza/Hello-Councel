package com.lawoffice.legalconsultationplatform.config;

import com.lawoffice.legalconsultationplatform.entities.*;
import com.lawoffice.legalconsultationplatform.entities.LawyerProfile;
import com.lawoffice.legalconsultationplatform.entities.enums.UserRole;
import com.lawoffice.legalconsultationplatform.entities.enums.AppointmentStatusType;
import com.lawoffice.legalconsultationplatform.repositories.LawyerProfileRepository;
import com.lawoffice.legalconsultationplatform.repositories.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Fixed Database Initializer for concrete User entity structure.
 */
@Component
public class DatabaseInitializer implements ApplicationListener<ContextRefreshedEvent> {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseInitializer.class);

    // Default admin credentials
    private static final String ADMIN_EMAIL = "admin@hellocounsel.com";
    private static final String ADMIN_PASSWORD = "Admin123!";
    private static final String ADMIN_LICENSE = "IL-2020-12345";

    // Test accounts
    private static final String CLIENT_EMAIL = "client@example.com";
    private static final String CLIENT_PASSWORD = "Client123!";

    private static final String CLIENT2_EMAIL = "client2@example.com";
    private static final String CLIENT2_PASSWORD = "Client1234";

    private static final String LAWYER2_EMAIL = "lawyer2@hellocounsel.com";
    private static final String LAWYER2_PASSWORD = "Lawyer123!";
    private static final String LAWYER2_LICENSE = "NY-2021-67890";

    // Repositories
    private final UserRepository userRepository;
    private final QuestionRepository questionRepository;
    private final BlogPostRepository blogPostRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final AppointmentRepository appointmentRepository;
    private final BlogAnnotationRepository blogAnnotationRepository;
    private final LawyerProfileRepository lawyerProfileRepository;
    private final PasswordEncoder passwordEncoder;

    private boolean initialized = false;

    public DatabaseInitializer(UserRepository userRepository,
                               QuestionRepository questionRepository,
                               BlogPostRepository blogPostRepository,
                               TimeSlotRepository timeSlotRepository,
                               AppointmentRepository appointmentRepository,
                               BlogAnnotationRepository blogAnnotationRepository,
                               LawyerProfileRepository lawyerProfileRepository,
                               PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.questionRepository = questionRepository;
        this.blogPostRepository = blogPostRepository;
        this.timeSlotRepository = timeSlotRepository;
        this.appointmentRepository = appointmentRepository;
        this.blogAnnotationRepository = blogAnnotationRepository;
        this.lawyerProfileRepository = lawyerProfileRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        if (initialized) {
            logger.debug("Database already initialized, skipping...");
            return;
        }

        logger.info("Starting comprehensive database initialization...");

        try {
            User admin = createAdminAccountIfNotExists();
            User client = createSampleClient();
            User lawyer2 = createSecondLawyer();
            User client2 = createSecondClient();

            createSampleQuestions(admin, client, lawyer2);
            createSampleBlogPosts(admin, lawyer2);
            createSampleTimeSlots(admin, lawyer2);
            createSampleAppointments(client, admin, lawyer2);
            createSampleAnnotations(admin, client);

            initialized = true;

        } catch (Exception e) {
            logger.error("Error during database initialization: {}", e.getMessage(), e);
        }
    }

    private User createAdminAccountIfNotExists() {
        if (userRepository.existsByEmail(ADMIN_EMAIL)) {
            logger.info("Admin account already exists: {}", ADMIN_EMAIL);
            return userRepository.findByEmail(ADMIN_EMAIL).get();
        }

        // Create and save user first
        User adminUser = new User(ADMIN_EMAIL, "Admin", "Lawyer",
                passwordEncoder.encode(ADMIN_PASSWORD), UserRole.LAWYER);
       // adminUser = userRepository.save(adminUser);

        // Then create profile with saved user
        LawyerProfile adminProfile = new LawyerProfile(adminUser, ADMIN_LICENSE,
                "General Practice", "5+ years",
                "System administrator and legal expert.");
        adminProfile.setVerified(true);
        //adminProfile = lawyerProfileRepository.save(adminProfile);

        // Link back and save again
        adminUser.setLawyerProfile(adminProfile);
        return userRepository.save(adminUser);
    }

    private User createSampleClient() {
        if (userRepository.existsByEmail(CLIENT_EMAIL)) {
            return userRepository.findByEmail(CLIENT_EMAIL).get();
        }

        User client = new User(CLIENT_EMAIL, "John", "Doe",
                passwordEncoder.encode(CLIENT_PASSWORD), UserRole.CLIENT);

        return userRepository.save(client);
    }

    private User createSecondClient() {
        if (userRepository.existsByEmail(CLIENT2_EMAIL)) {
            return userRepository.findByEmail(CLIENT2_EMAIL).get();
        }

        User client = new User(CLIENT2_EMAIL, "Aylin", "Jo",
                passwordEncoder.encode(CLIENT2_PASSWORD), UserRole.CLIENT);

        return userRepository.save(client);
    }

    private User createSecondLawyer() {
        if (userRepository.existsByEmail(LAWYER2_EMAIL)) {
            return userRepository.findByEmail(LAWYER2_EMAIL).get();
        }

        User lawyer2 = new User(LAWYER2_EMAIL, "Sarah", "Johnson",
                passwordEncoder.encode(LAWYER2_PASSWORD), UserRole.LAWYER);
        lawyer2 = userRepository.save(lawyer2);

        LawyerProfile profile = new LawyerProfile(lawyer2, LAWYER2_LICENSE,
                "Family Law", "3-5 years",
                "Specialized in family law matters including divorce, custody, and domestic relations.");
        profile.verify("Licensed family law attorney");
        profile = lawyerProfileRepository.save(profile);

        lawyer2.setLawyerProfile(profile);

        return userRepository.save(lawyer2);
    }

    private void createSampleQuestions(User admin, User client, User lawyer2) {
        if (questionRepository.count() > 0) {
            logger.info("Questions already exist, skipping sample creation");
            return;
        }

        // Client questions
        Question q1 = new Question(
                "What are my rights during a divorce proceeding?",
                "I am going through a divorce and my spouse is threatening to take everything. What legal rights do I have to protect my assets and ensure fair division of property? We have been married for 10 years and have two children.",
                "Family Law",
                client
        );
        questionRepository.save(q1);

        Question q2 = new Question(
                "Can my employer fire me for taking sick leave?",
                "I was recently diagnosed with a chronic condition and need to take regular medical leave. My employer has been making comments about my absences and I'm worried about job security. What protections do I have under employment law?",
                "Employment Law",
                client
        );
        questionRepository.save(q2);

        // Answered question to show the Q&A system working
        Question q3 = new Question(
                "How do I form an LLC for my small business?",
                "I want to start a small consulting business and heard that forming an LLC would provide liability protection. What are the steps I need to take and what documents do I need to file?",
                "Business Law",
                client
        );
        // Use the Question's business method to answer it
        q3.answerBy(admin, "To form an LLC, you'll need to: 1) Choose a unique business name, 2) File Articles of Organization with your state, 3) Create an Operating Agreement, 4) Obtain necessary licenses and permits, 5) Get an EIN from the IRS. I recommend consulting with a business attorney to ensure you meet all state-specific requirements.");
        questionRepository.save(q3);

        logger.info("Created {} sample questions", 3);
    }

    private void createSampleBlogPosts(User admin, User lawyer2) {
        if (blogPostRepository.count() > 0) {
            logger.info("Blog posts already exist, skipping sample creation");
            return;
        }

        // Admin blog post
        BlogPost post1 = new BlogPost(
                "Understanding Your Rights in Employment Disputes",
                "Employment disputes can be stressful and confusing. This comprehensive guide covers the most common workplace issues including wrongful termination, discrimination, harassment, and wage disputes. We'll explore your legal options and when you should consider consulting with an employment attorney.\n\nKey topics covered:\n- At-will employment vs. contractual employment\n- Protected classes under employment law\n- Documentation strategies\n- Filing complaints with government agencies\n- When to pursue legal action\n\nRemember, employment law varies by state, so it's important to understand the specific protections available in your jurisdiction.",
                "A comprehensive guide to understanding your legal rights in the workplace and when to seek professional help.",
                "Employment Law",
                admin
        );
        post1.publish(); // Use the BlogPost's business method
        blogPostRepository.save(post1);

        // Lawyer2 blog post
        BlogPost post2 = new BlogPost(
                "Navigating Child Custody Arrangements: A Parent's Guide",
                "Child custody decisions are among the most emotionally challenging aspects of family law. This guide helps parents understand the different types of custody arrangements and what factors courts consider when making custody decisions.\n\nTypes of Custody:\n- Physical custody vs. Legal custody\n- Joint custody vs. Sole custody\n- Temporary vs. Permanent arrangements\n\nFactors Courts Consider:\n- Best interests of the child\n- Parent-child relationships\n- Stability of home environments\n- Work schedules and availability\n- History of domestic violence\n\nRemember, the court's primary concern is always the best interests of the child. Working cooperatively with your co-parent, when possible, often leads to better outcomes for everyone involved.",
                "Essential information for parents navigating custody arrangements and understanding what courts consider.",
                "Family Law",
                lawyer2
        );
        post2.publish(); // Use the BlogPost's business method
        blogPostRepository.save(post2);

        // Draft post to test draft functionality
        BlogPost draft = new BlogPost(
                "Understanding Contract Law Basics",
                "This will be a comprehensive guide to contract law fundamentals...",
                "Learn the essential elements that make a contract legally binding.",
                "Contract Law",
                admin
        );
        // Keep as draft (don't call publish())
        blogPostRepository.save(draft);

        logger.info("Created {} sample blog posts (2 published, 1 draft)", 3);
    }

    private void createSampleTimeSlots(User admin, User lawyer2) {
        if (timeSlotRepository.count() > 0) {
            logger.info("Time slots already exist, skipping sample creation");
            return;
        }

        LocalDateTime tomorrow = LocalDateTime.now().plusDays(1);

        // Admin's time slots
        TimeSlot slot1 = new TimeSlot(admin,
                tomorrow.withHour(10).withMinute(0),
                tomorrow.withHour(11).withMinute(0),
                "General legal consultation available"
        );
        timeSlotRepository.save(slot1);

        TimeSlot slot2 = new TimeSlot(admin,
                tomorrow.withHour(14).withMinute(0),
                tomorrow.withHour(15).withMinute(0),
                "Business law consultation"
        );
        timeSlotRepository.save(slot2);

        // Lawyer2's time slots
        TimeSlot slot3 = new TimeSlot(lawyer2,
                tomorrow.plusDays(1).withHour(9).withMinute(0),
                tomorrow.plusDays(1).withHour(10).withMinute(0),
                "Family law consultation - divorce and custody matters"
        );
        timeSlotRepository.save(slot3);

        TimeSlot slot4 = new TimeSlot(lawyer2,
                tomorrow.plusDays(2).withHour(16).withMinute(0),
                tomorrow.plusDays(2).withHour(17).withMinute(0),
                "Family law consultation"
        );
        timeSlotRepository.save(slot4);

        logger.info("Created {} sample time slots", 4);
    }

    private void createSampleAppointments(User client, User admin, User lawyer2) {
        if (appointmentRepository.count() > 0) {
            logger.info("Appointments already exist, skipping sample creation");
            return;
        }

        // Get a time slot and create an appointment
        var timeSlots = timeSlotRepository.findAll();
        if (!timeSlots.isEmpty()) {
            TimeSlot slot = timeSlots.get(0);

            Appointment appointment = new Appointment(client, slot,
                    "I need legal advice regarding a contract dispute with my former employer. They are claiming I violated a non-compete clause, but I believe the clause is unenforceable. I would like to discuss my options and understand my rights in this situation.");
            appointment.setStatus(AppointmentStatusType.PENDING);

            // Mark the time slot as unavailable
            slot.setAvailable(false);
            timeSlotRepository.save(slot);

            appointmentRepository.save(appointment);

            logger.info("Created 1 sample appointment");
        }
    }

    private void createSampleAnnotations(User admin, User client) {
        var blogPosts = blogPostRepository.findByPublishedTrue();
        if (blogPosts.isEmpty()) {
            return;
        }

        // Add some helpful annotations
        BlogPost firstPost = blogPosts.get(0);
        BlogAnnotation annotation1 = new BlogAnnotation(firstPost, client, true);
        blogAnnotationRepository.save(annotation1);

        if (blogPosts.size() > 1) {
            BlogPost secondPost = blogPosts.get(1);
            BlogAnnotation annotation2 = new BlogAnnotation(secondPost, admin, true);
            blogAnnotationRepository.save(annotation2);
        }

        logger.info("Created sample blog annotations");
    }
}