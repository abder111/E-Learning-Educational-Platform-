package com.example.platform.service;

import com.example.platform.event.QuizCompletedEvent;
import com.example.platform.model.*;
import com.example.platform.repository.StudentMasteryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class MasteryService {

    private final StudentMasteryRepository masteryRepository;

    public MasteryService(StudentMasteryRepository masteryRepository) {
        this.masteryRepository = masteryRepository;
    }

    @Transactional
    public void updateMasteryFromQuiz(QuizCompletedEvent event) {
        Quiz quiz = event.getQuiz();
        User student = quiz.getStudent();
        Course course = quiz.getCourse();

        // For this phase, we assume the Question statement or explanation might contain
        // concept tags.
        // In a real system, we would have explicit Concept tags on questions.
        // For now, we will use a global "General" concept for the course,
        // or try to infer from question metadata if available.
        // Let's implement a simplified per-course mastery for now, and per-question
        // refinement later.

        // CRITICAL FINDING: We need to persist student answers to do granular mastery
        // updates.
        // For now, let's use the overall Quiz Score to update a general "Course
        // Mastery".
        // We update it ONLY ONCE per quiz completion, not per question.

        updateConceptMastery(student, course, "General", quiz.getScore() / 100.0);
    }

    // Improved method for future use when we track per-question correctness
    private void updateConceptMastery(User student, Course course, String concept, double performanceFactor) {
        Optional<StudentMastery> existing = masteryRepository.findByStudentAndCourseAndConceptTag(student, course,
                concept);

        StudentMastery mastery;
        if (existing.isPresent()) {
            mastery = existing.get();
            // Simple Moving Average-like update
            // New Score = 0.7 * Old + 0.3 * Performance
            double newScore = (mastery.getMasteryScore() * 0.7) + (performanceFactor * 0.3);
            mastery.setMasteryScore(Math.min(1.0, Math.max(0.0, newScore)));
        } else {
            mastery = new StudentMastery(student, course, concept, performanceFactor);
        }

        masteryRepository.save(mastery);
    }
}
