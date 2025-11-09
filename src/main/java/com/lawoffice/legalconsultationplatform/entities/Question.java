package com.lawoffice.legalconsultationplatform.entities;
import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "questions")
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 2000)
    @Lob
    private String content;

    @Column(nullable = false, length = 50)
    private String category;

    @Column(nullable = false)
    private LocalDateTime askedDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @Column(name = "lawyer_response", length = 2000)
    @Lob
    private String lawyerResponse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responding_lawyer_id")
    private User respondingLawyer;

    @Column(name = "answered_date")
    private LocalDateTime answeredDate;

    // ============================================================================
    // CONSTRUCTORS
    // ============================================================================

    public Question() {
        this.askedDate = LocalDateTime.now();
    }

    public Question(String title, String content, String category, User author) {
        this();
        this.title = title;
        this.content = content;
        this.category = category;
        this.author = author;
    }

    // ============================================================================
    // BUSINESS METHODS
    // ============================================================================

    /**
     * Answers the question with lawyer response.
     */
    public void answerBy(User lawyer, String responseContent) {
        if (isAnswered()) {
            throw new IllegalStateException("Question already answered");
        }

        this.respondingLawyer = lawyer;
        this.lawyerResponse = responseContent;
        this.answeredDate = LocalDateTime.now();
    }

    /**
     * Checks if the question has been answered.
     */
    public boolean isAnswered()
    {
        return lawyerResponse != null && !lawyerResponse.trim().isEmpty();
    }
    /**
     * Checks if the question is pending (not answered).
     */
    public boolean isPending() {
        return !isAnswered();
    }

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

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public LocalDateTime getAskedDate() {
        return askedDate;
    }

    public void setAskedDate(LocalDateTime askedDate) {
        this.askedDate = askedDate;
    }

    public User getAuthor() {
        return author;
    }

    public void setAuthor(User author) {
        this.author = author;
    }

    public String getLawyerResponse() {
        return lawyerResponse;
    }

    public void setLawyerResponse(String lawyerResponse) {
        this.lawyerResponse = lawyerResponse;
    }

    public User getRespondingLawyer() {
        return respondingLawyer;
    }

    public void setRespondingLawyer(User respondingLawyer) {
        this.respondingLawyer = respondingLawyer;
    }

    public void setAnsweredDate(LocalDateTime answeredDate) {
        this.answeredDate = answeredDate;
    }

    public LocalDateTime getAnsweredDate() {
        return this.answeredDate;
    }
}