package com.example.platform.event;

import com.example.platform.model.Quiz;
import org.springframework.context.ApplicationEvent;

import java.time.LocalDateTime;

public class QuizCompletedEvent extends ApplicationEvent {

    private final Quiz quiz;
    private final LocalDateTime completedAt;

    public QuizCompletedEvent(Object source, Quiz quiz) {
        super(source);
        this.quiz = quiz;
        this.completedAt = LocalDateTime.now();
    }

    public Quiz getQuiz() {
        return quiz;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
}
