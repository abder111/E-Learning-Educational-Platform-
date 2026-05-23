package com.example.platform.listener;

import com.example.platform.ai.FeedbackAgent;
import com.example.platform.ai.MasteryAgent;
import com.example.platform.event.QuizCompletedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class AIEventListener {

    private final FeedbackAgent feedbackAgent;
    private final MasteryAgent masteryAgent;

    public AIEventListener(FeedbackAgent feedbackAgent, MasteryAgent masteryAgent) {
        this.feedbackAgent = feedbackAgent;
        this.masteryAgent = masteryAgent;
    }

    @Async
    @EventListener
    public void handleQuizCompleted(QuizCompletedEvent event) {
        System.out.println("Event Received: QuizCompletedEvent for quiz " + event.getQuiz().getId());
        feedbackAgent.generateFeedback(event);
        masteryAgent.updateStudentModel(event);
    }
}
