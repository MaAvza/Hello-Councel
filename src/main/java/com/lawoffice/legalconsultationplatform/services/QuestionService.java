package com.lawoffice.legalconsultationplatform.services;

import com.lawoffice.legalconsultationplatform.entities.LawyerProfile;
import com.lawoffice.legalconsultationplatform.entities.Question;
import com.lawoffice.legalconsultationplatform.entities.User;
import com.lawoffice.legalconsultationplatform.exceptions.NotFoundException;
import com.lawoffice.legalconsultationplatform.exceptions.UnauthorizedException;
import com.lawoffice.legalconsultationplatform.repositories.LawyerProfileRepository;
import com.lawoffice.legalconsultationplatform.repositories.QuestionRepository;
import com.lawoffice.legalconsultationplatform.exceptions.ValidationException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service for managing questions with daily posting limits and business logic.
 */
@Service
@Transactional
public class QuestionService {

    private static final int DAILY_QUESTION_LIMIT = 2;

    @Autowired
    private LawyerProfileRepository lawyerProfileRepository;
    @Autowired
    private QuestionRepository questionRepository;

    /**
     * Submits a new question after validating daily limits.
     */
    @Transactional
    public Question submitQuestion(String title, String content, String category, User author) {
        // Validate user
        if (author == null) {
            throw new UnauthorizedException("Must be logged in to post questions");
        }

        if (author.isLawyer()) {
            throw new UnauthorizedException("Lawyers cannot post questions");
        }

        // Check daily limit for clients
        if (!canUserPostQuestion(author)) {
            throw new ValidationException("Daily question limit exceeded. You can post " +
                    getRemainingQuestionsForUser(author) + " more questions tomorrow.");
        }

        Question question = new Question(title, content, category, author);
        return questionRepository.save(question);
    }

    /**
     * Checks if user can post a question (within daily limit for clients).
     */
    public boolean canUserPostQuestion(User user) {
        if (user == null || user.isLawyer()) {
            return false;
        }

        LocalDateTime twentyFourHoursAgo = LocalDateTime.now().minusHours(24);
        long questionsToday = questionRepository.countByAuthorAndAskedDateAfter(user, twentyFourHoursAgo);

        return questionsToday < DAILY_QUESTION_LIMIT;
    }

    /**
     * Gets remaining questions user can post today.
     */
    public int getRemainingQuestionsForUser(User user) {
        if (user == null || user.isLawyer()) {
            return 0;
        }

        LocalDateTime twentyFourHoursAgo = LocalDateTime.now().minusHours(24);
        long questionsToday = questionRepository.countByAuthorAndAskedDateAfter(user, twentyFourHoursAgo);

        return Math.max(0, DAILY_QUESTION_LIMIT - (int)questionsToday);
    }

    /**
     * Answers a question (only lawyers can answer).
     */
    @Transactional
    public Question answerQuestion(Long questionId, String response, User lawyer) {
        if (lawyer == null || !lawyer.isLawyer()) {
            throw new UnauthorizedException("Only lawyers can answer questions");
        }

        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new NotFoundException("Question not found"));

        if (question.isAnswered()) {
            throw new ValidationException("Question has already been answered");
        }

        // Answer the question
        question.answerBy(lawyer, response);
        Question savedQuestion = questionRepository.save(question);

        // Update lawyer's statistics
        if (lawyer.getLawyerProfile() != null) {
            LawyerProfile profile = lawyer.getLawyerProfile();
            lawyerProfileRepository.save(profile);
        }
        return savedQuestion;
    }

    /**
     * Gets all questions for display in chronological feed.
     */
    public List<Question> getAllQuestions(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("askedDate").descending());
        return questionRepository.findAll(pageable).getContent();
    }


    /**
     * Gets questions by specific user.
     */
    public List<Question> getQuestionsByUser(User user)
    {
        if (user == null) {
            return List.of();
        }
        return questionRepository.findByAuthorOrderByAskedDateDesc(user);
    }

    /**
     * Gets unanswered questions for lawyer dashboard.
     */
    public List<Question> getUnansweredQuestions() {
        return questionRepository.findUnansweredQuestionsOrderByAskedDate();
    }

}