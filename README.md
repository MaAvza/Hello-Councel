# HelloCounsel - Legal Consultation Platform
### Maya Avezbakiev
### mayaave@jmc.edu.ac.il
### Updated: July 25, 2025

<br>A Spring Boot web application that connects clients with legal professionals for expert consultation and advice.

## Project Overview

HelloCounsel is a comprehensive legal consultation platform that serves as both a public-facing business presence and a private client management system. The platform allows clients to ask legal questions, book appointments with lawyers, and access legal insights through blog posts. Lawyers can answer questions, manage appointments, publish educational content, and oversee platform activity.
**📺 [View Demo Video](https://www.youtube.com/watch?v=AE9EpLRgpME&ab_channel=MayaAvezbakiev)**

## Recent Updates (July 2025)

### Bug Fixes
- **Fixed Registration Page**: Resolved Thymeleaf template issues causing registration failures
- **Fixed Client Dashboard**: Corrected null pointer exceptions and missing data bindings
- **Fixed Ask Question Page**: Resolved authentication and user context issues
- **Fixed Feed Page**: Corrected blog post and question display issues

### Improvements
- **Enhanced Error Handling**: Added comprehensive null checks and safe navigation operators
- **Improved Data Flow**: Fixed controller methods to properly pass data to views
- **Better User Experience**: Consistent navigation and proper error messages
- **Code Cleanup**: Removed deprecated methods and improved service layer

## Features

### For Clients
- **Ask Legal Questions**: Submit detailed legal questions and receive expert answers from qualified lawyers (2 questions per day limit)
- **Book Appointments**: Schedule one-on-one consultations with legal professionals
- **Browse Legal Insights**: Access educational blog posts and answered questions
- **Personal Dashboard**: Track submitted questions, manage appointments, and view consultation history

### For Lawyers
- **Answer Questions**: Provide expert responses to client legal inquiries
- **Manage Appointments**: Create time slots, approve/reject appointment requests, and manage schedule
- **Publish Content**: Create and publish educational blog posts on legal topics
- **Admin Panel**: Overview platform activity, manage content, and view analytics

### Platform Features
- **User Authentication**: Secure registration and login system with role-based access
- **Content Management**: Organized Q&A system with categorization and search functionality
- **Appointment System**: Complete booking workflow from slot creation to consultation completion

## Database Design

The application uses the following main entities:

### User Entity
- Manages all user accounts (clients and lawyers)
- Stores basic user information and authentication credentials
- Links to LawyerProfile for lawyer-specific information
- Uses enum-based role system (CLIENT, LAWYER)

### LawyerProfile Entity
- Stores lawyer-specific information (license number, specialization, experience)
- Includes verification status and professional bio
- One-to-one relationship with User entity
- License format validation: STATE-YYYY-NNNNN

### Question Entity
- Manages the Q&A system
- Stores client questions and lawyer responses
- Includes status tracking and categorization
- Tracks answered/unanswered status with timestamps

### BlogPost Entity
- Handles lawyer-published educational content
- Includes content management and publication workflow
- Category-based organization for easy browsing
- Supports draft and published states

### Appointment & TimeSlot Entities
- TimeSlot: Lawyers create available consultation slots
- Appointment: Clients book specific time slots with approval workflow
- Supports appointment lifecycle from request to completion
- Status types: PENDING, APPROVED, REJECTED, COMPLETED, CANCELLED

## Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6+

 **Access the application**
   - Open your browser and go to `http://localhost:8080`
   - The H2 database console is available at `http://localhost:8080/h2-console`
   - Use JDBC URL: `jdbc:h2:mem:testdb` (username: sa, no password)

### Test Accounts

The application comes with pre-configured test accounts for demonstration:

**Admin/Lawyer Account:**
- Email: `admin@hellocounsel.com`
- Password: `Admin123!`
- Features: Full admin access, blog creation, question answering, appointment management

**Client Account:**
- Email: `client@example.com`
- Password: `Client123!`
- Features: Question posting, appointment booking, content browsing

**Second Client Account:**
- Email: `client2@example.com`
- Password: `Client1234`
- Features: Additional client for testing interactions

**Second Lawyer Account:**
- Email: `lawyer2@hellocounsel.com`
- Password: `Lawyer123!`
- Features: Family law specialist with time slot management

## Usage Guide

### For New Users

1. **Registration**: Create an account by selecting either "Client" or "Lawyer" role
2. **Lawyer Registration**: Requires additional information including license number (format: STATE-YYYY-NNNNN) and specialization
3. **Client Features**: After registration, clients can immediately start asking questions and booking appointments
4. **Lawyer Features**: Lawyers can create content, answer questions, and manage their consultation schedule

### Workflows

**Asking a Question (Client):**
1. Navigate to "Ask Question" from dashboard or navigation menu
2. Provide a descriptive title (minimum 10 characters)
3. Write detailed question content (minimum 50 characters)
4. Select appropriate legal category
5. Submit for lawyer review (2 questions per day limit)

**Booking an Appointment (Client):**
1. Browse available time slots in "Book Appointments"
2. Select desired lawyer and time slot
3. Provide detailed description of legal matter
4. Acknowledge terms and submit request
5. Wait for lawyer approval

**Managing Appointments (Lawyer):**
1. Access "Manage Appointments" from navigation
2. Create available time slots with start/end times
3. Review pending appointment requests
4. Approve or reject with notes
5. View upcoming confirmed appointments

**Creating Blog Posts (Lawyer):**
1. Navigate to "Write Blog" from navigation
2. Enter title, category, and summary
3. Write comprehensive content (minimum 200 characters)
4. Submit to publish immediately

## Key Design Decisions

### Architecture
- **MVC Pattern**: Clear separation of concerns with Spring MVC
- **Service Layer**: Business logic encapsulated in dedicated service classes
- **Repository Pattern**: Data access abstraction with Spring Data JPA
- **Exception Handling**: Custom exceptions with global handler for consistent error management

### Security
- **Role-based Access**: Clients and lawyers have different permissions
- **Authentication**: Spring Security with custom user details service
- **Authorization**: Method-level security for sensitive operations
- **Password Encoding**: BCrypt password encryption

### User Experience
- **Responsive Design**: Mobile-first approach with Bootstrap 5
- **Progressive Enhancement**: Works without JavaScript, enhanced with it
- **Accessibility**: Proper contrast, semantic HTML, keyboard navigation
- **Form Validation**: Client-side and server-side validation

### Business Logic
- **Question Limits**: Clients limited to 2 questions per 24-hour rolling period
- **Appointment Workflow**: Multi-step process with approval system
- **Content Moderation**: Lawyer-only content creation and question answering
- **Time Slot Management**: Conflict prevention and availability tracking

## Project Structure

```
src/main/
├── java/com/lawoffice/legalconsultationplatform/
│   ├── config/           # Configuration classes (Security, Database init)
│   ├── controllers/      # MVC Controllers
│   ├── entities/         # JPA Entities
│   ├── exceptions/       # Custom exception classes
│   ├── repositories/     # Data access layer
│   ├── security/         # Security utilities
│   └── services/         # Business logic layer
└── resources/
    ├── static/css/       # Custom CSS files
    └── templates/        # Thymeleaf templates
        ├── appointment/  # Appointment-related views
        ├── content/      # Q&A and blog views
        └── profile/      # User dashboard views
```

## Known Issues & Future Enhancements

### Resolved Issues
-  Registration page Thymeleaf discrepancies
-  Client dashboard null pointer exceptions
-  Ask question page authentication issues
-  Feed page content display problems

### Future Enhancements
- Email notifications for appointment confirmations
- Advanced search and filtering for Q&A
- Real-time chat consultation feature
- Payment integration for consultation fees
- Enhanced analytics dashboard for lawyers
- Multi-language support
- File upload for legal documents
