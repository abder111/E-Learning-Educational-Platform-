package com.example.platform.ai;

import com.example.platform.event.QuizCompletedEvent;
import com.example.platform.service.MasteryService;
import org.springframework.stereotype.Component;

@Component
public class MasteryAgent {

    private final MasteryService masteryService;

    public MasteryAgent(MasteryService masteryService) {
        this.masteryService = masteryService;
    }

    public void updateStudentModel(QuizCompletedEvent event) {
        System.out.println("MasteryAgent: Updating student model for student " + event.getQuiz().getStudent().getId());
        masteryService.updateMasteryFromQuiz(event);
    }
}
