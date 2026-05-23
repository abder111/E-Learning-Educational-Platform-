package com.example.platform.controller;

import com.example.platform.model.Flashcard;
import com.example.platform.service.StudyService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/student/course/{id}")
public class StudyController {

    private final StudyService studyService;
    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper;

    public StudyController(StudyService studyService, com.fasterxml.jackson.databind.ObjectMapper objectMapper) {
        this.studyService = studyService;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/flashcards")
    public String viewFlashcards(@PathVariable Long id, Model model) {
        List<Flashcard> flashcards = studyService.getOrCreateFlashcards(id);
        model.addAttribute("flashcards", flashcards);
        try {
            model.addAttribute("flashcardsJson", objectMapper.writeValueAsString(flashcards));
        } catch (Exception e) {
            model.addAttribute("flashcardsJson", "[]");
        }
        model.addAttribute("courseId", id);
        return "student/flashcards";
    }

    @GetMapping("/roadmap")
    public String viewRoadmap(@PathVariable Long id, Model model) {
        String roadmap = studyService.getOrCreateRoadmap(id);
        model.addAttribute("roadmap", roadmap);
        model.addAttribute("courseId", id);
        return "student/roadmap";
    }

    @org.springframework.web.bind.annotation.PostMapping("/flashcards/regenerate")
    public String regenerateFlashcards(@PathVariable Long id) {
        studyService.regenerateDeck(id);
        return "redirect:/student/course/" + id + "/flashcards";
    }

    @org.springframework.web.bind.annotation.PostMapping("/flashcards/delete")
    public String deleteFlashcards(@PathVariable Long id) {
        studyService.deleteDeck(id);
        return "redirect:/student/course/" + id + "/flashcards";
    }

    @org.springframework.web.bind.annotation.PostMapping("/roadmap/regenerate")
    public String regenerateRoadmap(@PathVariable Long id) {
        studyService.regenerateRoadmap(id);
        return "redirect:/student/course/" + id + "/roadmap";
    }

    @org.springframework.web.bind.annotation.PostMapping("/flashcards/add-more")
    public String addMoreCards(@PathVariable Long id) {
        studyService.addMoreCards(id);
        return "redirect:/student/course/" + id + "/flashcards";
    }
}
