package com.lawoffice.legalconsultationplatform.repositories;

import com.lawoffice.legalconsultationplatform.entities.Question;
import com.lawoffice.legalconsultationplatform.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {

    /**
     * Finds questions by author ordered by date.
     */
    List<Question> findByAuthorOrderByAskedDateDesc(User author);

    /**
     * Finds unanswered questions.
     */
    @Query("SELECT q FROM Question q WHERE q.lawyerResponse IS NULL ORDER BY q.askedDate ASC")
    List<Question> findUnansweredQuestionsOrderByAskedDate();

    /**
     * Counts questions posted by user after specific date (for daily limit).
     */
    long countByAuthorAndAskedDateAfter(User author, LocalDateTime afterDate);

    // removed all unused methods
}