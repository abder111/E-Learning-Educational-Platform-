package com.example.platform.service;

import com.example.platform.ai.AgentIA;
import com.example.platform.model.Course;
import com.example.platform.model.Question;
import com.example.platform.model.Quiz;
import com.example.platform.model.User;
import com.example.platform.repository.CourseRepository;
import com.example.platform.repository.QuizRepository;
import com.example.platform.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@Disabled("Mockito incompatibility with Java 25 on this system")
@ExtendWith(MockitoExtension.class)
class QuizServiceTest {

    @Mock
    private QuizRepository quizRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AgentIA agentIA;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private QuizService quizService;

    private Quiz quiz;
    private Question question1;
    private Question question2;

    @BeforeEach
    void setUp() {
        quiz = new Quiz();
        quiz.setId(1L);
        quiz.setQuestions(new ArrayList<>());

        question1 = new Question();
        question1.setType(com.example.platform.model.QuestionType.MULTIPLE_CHOICE);
        question1.setChoices(new ArrayList<>());
        // Correct answer at index 1
        question1.getChoices().add(new com.example.platform.model.Choice("A", false));
        question1.getChoices().add(new com.example.platform.model.Choice("B", true));
        quiz.getQuestions().add(question1);

        question2 = new Question();
        question2.setType(com.example.platform.model.QuestionType.MULTIPLE_CHOICE);
        question2.setChoices(new ArrayList<>());
        // Correct answer at index 0
        question2.getChoices().add(new com.example.platform.model.Choice("C", true));
        question2.getChoices().add(new com.example.platform.model.Choice("D", false));
        quiz.getQuestions().add(question2);
    }

    @Test
    void testSubmitQuiz_AllCorrect() {
        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));

        List<String> answers = Arrays.asList("1", "0"); // Correct, Correct
        quizService.submitQuiz(1L, answers);

        assertEquals(100.0, quiz.getScore());
        verify(quizRepository).save(quiz);
    }

    @Test
    void testSubmitQuiz_HalfCorrect() {
        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));

        List<String> answers = Arrays.asList("1", "1"); // Correct, Wrong
        quizService.submitQuiz(1L, answers);

        assertEquals(50.0, quiz.getScore());
        verify(quizRepository).save(quiz);
    }

    @Test
    void testSubmitQuiz_AllWrong() {
        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));

        List<String> answers = Arrays.asList("0", "1"); // Wrong, Wrong
        quizService.submitQuiz(1L, answers);

        assertEquals(0.0, quiz.getScore());
        verify(quizRepository).save(quiz);
    }

    @Test
    void testSubmitQuiz_WithNullAnswers() {
        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));

        List<String> answers = Arrays.asList("1", null); // Correct, Skipped
        quizService.submitQuiz(1L, answers);

        // 1 out of 2 correct = 50%
        assertEquals(50.0, quiz.getScore());
        verify(quizRepository).save(quiz);
    }

    @Test
    void testGenerateQuiz_AdaptiveDifficulty_Hard() {
        User student = new User();
        student.setId(1L);
        Course course = new Course();
        course.setId(10L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(student));
        when(courseRepository.findById(10L)).thenReturn(Optional.of(course));

        // Mock past quizzes with high scores
        Quiz highScoreQuiz = new Quiz();
        highScoreQuiz.setScore(90.0);
        when(quizRepository.findByStudentAndCourse(student, course))
                .thenReturn(Collections.singletonList(highScoreQuiz));

        // Mock AgentIA to avoid NPE (we won't check the output quiz structure in this
        // minimal test, just the call)
        when(agentIA.generateQuiz(eq(10L), eq(null), eq("HARD"), eq(5))).thenReturn("[]");
        // Mock ObjectMapper to return an empty array or handle "[]"
        // Since we are mocking objectMapper validation logic in QuizService might fail
        // if we don't return valid list
        // For this test, we just want to verify agentIA is called with "HARD"
        // A simpler way is to catch the exception or mock more deeply.
        // Let's rely on the verify() call.

        try {
            quizService.generateQuiz(10L, 1L);
        } catch (Exception e) {
            // Ignore parsing errors, we only care about the AgentIA call arguments here
        }

        verify(agentIA).generateQuiz(eq(10L), any(), eq("HARD"), eq(5));
    }

    @Test
    void testGenerateQuiz_AdaptiveDifficulty_Easy() {
        User student = new User();
        student.setId(1L);
        Course course = new Course();
        course.setId(10L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(student));
        when(courseRepository.findById(10L)).thenReturn(Optional.of(course));

        // Mock past quizzes with low scores
        Quiz lowScoreQuiz = new Quiz();
        lowScoreQuiz.setScore(30.0);
        when(quizRepository.findByStudentAndCourse(student, course))
                .thenReturn(Collections.singletonList(lowScoreQuiz));

        when(agentIA.generateQuiz(eq(10L), eq(null), eq("EASY"), eq(5))).thenReturn("[]");

        try {
            quizService.generateQuiz(10L, 1L);
        } catch (Exception e) {
            // Ignore parsing errors
        }

        verify(agentIA).generateQuiz(eq(10L), any(), eq("EASY"), eq(5));
    }
}
