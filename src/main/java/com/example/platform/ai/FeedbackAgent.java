package com.example.platform.ai;

import com.example.platform.event.QuizCompletedEvent;
import com.example.platform.model.Quiz;
import com.example.platform.model.QuizFeedback;
import com.example.platform.repository.QuizFeedbackRepository;
import org.springframework.stereotype.Component;

@Component
public class FeedbackAgent {

    private final GroqClient groqClient;
    private final QuizFeedbackRepository feedbackRepository;

    public FeedbackAgent(GroqClient groqClient, QuizFeedbackRepository feedbackRepository) {
        this.groqClient = groqClient;
        this.feedbackRepository = feedbackRepository;
    }

    public void generateFeedback(QuizCompletedEvent event) {
        Quiz quiz = event.getQuiz();
        System.out.println("FeedbackAgent: Generating feedback for quiz " + quiz.getId());

        String systemPrompt = "You are an encouraging teacher. Analyze the student's performance and provide brief, constructive feedback. "
                +
                "Focus on the score and the subject matter. Keep it under 50 words. Be direct.";

        String userPrompt = String.format("Subject: %s. Difficulty: %s. Score: %.1f%%.",
                quiz.getCourse().getTitle(), quiz.getLevel(), quiz.getScore());

        try {
            String aiResponse = groqClient.chat(systemPrompt, userPrompt);

            QuizFeedback feedback = new QuizFeedback(quiz, aiResponse);
            feedbackRepository.save(feedback);

            System.out.println("Feedback saved: " + aiResponse);
        } catch (Exception e) {
            System.err.println("Failed to generate feedback: " + e.getMessage());
        }
    }
}
