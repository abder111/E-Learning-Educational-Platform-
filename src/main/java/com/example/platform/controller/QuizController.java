package com.example.platform.controller;

import com.example.platform.model.Quiz;
import com.example.platform.model.User;
import com.example.platform.service.QuizService;
import com.example.platform.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
@RequestMapping("/quiz")
public class QuizController {

    private final QuizService quizService;
    private final UserService userService;

    public QuizController(QuizService quizService, UserService userService) {
        this.quizService = quizService;
        this.userService = userService;
    }

    @PostMapping("/generate")
    public String generateQuiz(@RequestParam Long courseId, Principal principal) {
        User student = userService.findByUsername(principal.getName()).orElseThrow();
        Quiz quiz = quizService.generateQuiz(courseId, student.getId());
        return "redirect:/quiz/" + quiz.getId();
    }

    @GetMapping("/{id}")
    public String viewQuiz(@PathVariable Long id, Model model) {
        Quiz quiz = quizService.getQuiz(id);
        model.addAttribute("quiz", quiz);
        return "quiz/take";
    }

    @PostMapping("/{id}/submit")
    public String submitQuiz(@PathVariable Long id, @RequestParam java.util.Map<String, String> allParams) {
        Quiz quiz = quizService.getQuiz(id);
        java.util.List<String> answers = new java.util.ArrayList<>();

        // Initialize list with nulls
        for (int i = 0; i < quiz.getQuestions().size(); i++) {
            answers.add(null);
        }

        // Parse q0=1, q1=some_text
        for (java.util.Map.Entry<String, String> entry : allParams.entrySet()) {
            if (entry.getKey().startsWith("q")) {
                try {
                    int questionIndex = Integer.parseInt(entry.getKey().substring(1));
                    String value = entry.getValue();
                    if (questionIndex >= 0 && questionIndex < answers.size()) {
                        answers.set(questionIndex, value);
                    }
                } catch (NumberFormatException e) {
                    // ignore invalid key format
                }
            }
        }

        quizService.submitQuiz(id, answers);
        return "redirect:/quiz/" + id + "/result";
    }

    @GetMapping("/{id}/result")
    public String viewResult(@PathVariable Long id, Model model) {
        Quiz quiz = quizService.getQuiz(id);
        model.addAttribute("quiz", quiz);
        return "quiz/result";
    }
}
