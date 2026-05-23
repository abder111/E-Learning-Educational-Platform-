package com.example.platform.repository;

import com.example.platform.model.Quiz;
import com.example.platform.model.QuizFeedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface QuizFeedbackRepository extends JpaRepository<QuizFeedback, Long> {
    Optional<QuizFeedback> findByQuiz(Quiz quiz);
}
