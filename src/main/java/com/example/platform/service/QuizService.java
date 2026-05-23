package com.example.platform.service;

import com.example.platform.ai.AgentIA;
import com.example.platform.model.*;
import com.example.platform.repository.QuizRepository;
import com.example.platform.repository.CourseRepository;
import com.example.platform.repository.UserRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.platform.event.QuizCompletedEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class QuizService {

    private final QuizRepository quizRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final AgentIA agentIA;
    private final ObjectMapper objectMapper;
    private final EnrollmentService enrollmentService;
    private final ApplicationEventPublisher eventPublisher;
    private final GamificationService gamificationService;

    public QuizService(QuizRepository quizRepository,
            CourseRepository courseRepository,
            UserRepository userRepository,
            AgentIA agentIA,
            ObjectMapper objectMapper,
            EnrollmentService enrollmentService,
            ApplicationEventPublisher eventPublisher,
            GamificationService gamificationService) {
        this.quizRepository = quizRepository;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.agentIA = agentIA;
        this.objectMapper = objectMapper;
        this.enrollmentService = enrollmentService;
        this.eventPublisher = eventPublisher;
        this.gamificationService = gamificationService;
    }

    @Transactional
    public Quiz generateQuiz(Long courseId, Long studentId) {
        Course course = courseRepository.findById(courseId).orElseThrow(() -> new RuntimeException("Course not found"));
        User student = userRepository.findById(studentId).orElseThrow(() -> new RuntimeException("Student not found"));

        // Agent Logic: Determine Difficulty based on history
        List<Quiz> pastQuizzes = quizRepository.findByStudentAndCourse(student, course);
        String difficulty = "MEDIUM";

        double averageScore = pastQuizzes.stream()
                .filter(q -> q.getScore() != null)
                .mapToDouble(Quiz::getScore)
                .average()
                .orElse(-1.0);

        if (averageScore >= 80.0) {
            difficulty = "HARD"; // Challenging
        } else if (averageScore >= 0 && averageScore < 50.0) {
            difficulty = "EASY"; // Remediation
        }

        // Dynamic Question Count Logic
        String content = (course.getContent() != null && !course.getContent().isEmpty()) ? course.getContent()
                : course.getTitle();
        int questionCount = Math.min(15, Math.max(5, content.length() / 500));
        System.out.println(
                "DEBUG: Calculated question count: " + questionCount + " for content length: " + content.length());

        // Generate Quiz via Agent -> RAG -> LLM
        String jsonResponse = agentIA.generateQuiz(courseId, course.getTitle(), difficulty, questionCount);

        // Robust JSON extraction
        int startIndex = jsonResponse.indexOf("[");
        int endIndex = jsonResponse.lastIndexOf("]");

        if (startIndex >= 0 && endIndex > startIndex) {
            jsonResponse = jsonResponse.substring(startIndex, endIndex + 1);
        } else {
            System.err.println("ERROR: No JSON array found in quiz response. Raw response: " + jsonResponse);
            throw new RuntimeException("AI did not return a valid JSON quiz format");
        }

        List<GeneratedQuestionDto> dtos;
        try {
            dtos = objectMapper.readValue(jsonResponse, new TypeReference<List<GeneratedQuestionDto>>() {
            });
        } catch (JsonProcessingException e) {
            System.err.println("DEBUG: Failed to parse JSON: " + jsonResponse);
            throw new RuntimeException("Failed to parse AI response: " + e.getMessage());
        }

        // Create Quiz Entity
        Quiz quiz = new Quiz();
        quiz.setCourse(course);
        quiz.setStudent(student);
        quiz.setLevel(difficulty);

        // Dynamic Duration Calculation (3 to 15 mins)
        double durationPerQuestion = switch (difficulty) {
            case "EASY" -> 1.0;
            case "HARD" -> 2.0;
            default -> 1.5; // MEDIUM
        };
        int calculatedDuration = (int) Math.round(questionCount * durationPerQuestion);
        int finalDuration = Math.max(3, Math.min(15, calculatedDuration));

        quiz.setDuration(finalDuration);
        quiz.setQuestions(new ArrayList<>());

        // Convert DTOs to Question entities
        for (GeneratedQuestionDto dto : dtos) {
            Question q = new Question();
            q.setStatement(dto.statement);
            q.setExplanation(dto.explanation);

            // Map Type
            try {
                q.setType(QuestionType.valueOf(dto.type));
            } catch (Exception e) {
                q.setType(QuestionType.MULTIPLE_CHOICE); // Fallback
            }

            q.setChoices(new ArrayList<>());
            q.setQuiz(quiz); // Link back to quiz

            if (dto.choices != null) {
                for (int i = 0; i < dto.choices.size(); i++) {
                    Choice c = new Choice();
                    c.setText(dto.choices.get(i));
                    c.setCorrect(i == dto.correctIndex);
                    c.setQuestion(q);
                    q.getChoices().add(c);
                }
            }
            quiz.getQuestions().add(q);
        }

        return quizRepository.save(quiz);
    }

    public Quiz getQuiz(Long quizId) {
        return quizRepository.findById(quizId).orElseThrow(() -> new RuntimeException("Quiz not found"));
    }

    @Transactional
    public void submitQuiz(Long quizId, List<String> submittedAnswers) {
        Quiz quiz = getQuiz(quizId);
        int correctCount = 0;
        int totalQuestions = quiz.getQuestions().size();

        for (int i = 0; i < totalQuestions; i++) {
            if (i >= submittedAnswers.size() || submittedAnswers.get(i) == null) {
                continue; // Skipped
            }

            String answerStr = submittedAnswers.get(i);
            Question question = quiz.getQuestions().get(i);

            if (question.getType() == QuestionType.MULTIPLE_CHOICE || question.getType() == QuestionType.TRUE_FALSE) {
                try {
                    int selectedIndex = Integer.parseInt(answerStr);
                    if (selectedIndex >= 0 && selectedIndex < question.getChoices().size()) {
                        if (question.getChoices().get(selectedIndex).isCorrect()) {
                            correctCount++;
                        }
                    }
                } catch (NumberFormatException e) {
                    // Invalid format for choice index
                }
            }
        }

        double score = ((double) correctCount / totalQuestions) * 100.0;
        quiz.setScore(score);
        quizRepository.save(quiz);

        // Validation Logic: If score >= 60, validate enrollment
        if (score >= 60.0) {
            enrollmentService.validateEnrollment(quiz.getStudent().getId(), quiz.getCourse().getId());
        }

        // Check for Gamification Badges
        gamificationService.checkQuizAchievement(quiz.getStudent(), (int) score);

        // Publish Event for AI Agents
        eventPublisher.publishEvent(new QuizCompletedEvent(this, quiz));
    }

    public long count() {
        return quizRepository.count();
    }

    // DTO Helper for JSON parsing
    public static class GeneratedQuestionDto {
        public String type; // Matches QuestionType enum
        public String statement;
        public List<String> choices;
        public int correctIndex;
        public String explanation;
    }
}
