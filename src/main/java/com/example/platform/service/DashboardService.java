package com.example.platform.service;

import com.example.platform.dto.QuestionStats;
import com.example.platform.dto.StudentRiskProfile;
import com.example.platform.model.Course;
import com.example.platform.model.Quiz;
import com.example.platform.model.User;
import com.example.platform.repository.CourseRepository;
import com.example.platform.repository.QuizRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final CourseRepository courseRepository;
    private final QuizRepository quizRepository;
    private final EnrollmentService enrollmentService;

    public DashboardService(CourseRepository courseRepository, QuizRepository quizRepository,
            EnrollmentService enrollmentService) {
        this.courseRepository = courseRepository;
        this.quizRepository = quizRepository;
        this.enrollmentService = enrollmentService;
    }

    /**
     * Get performance distribution across all teacher's courses
     * Returns map of score ranges to student counts
     */
    public Map<String, Integer> getPerformanceDistribution(User teacher) {
        Map<String, Integer> distribution = new LinkedHashMap<>();
        distribution.put("0-20%", 0);
        distribution.put("20-40%", 0);
        distribution.put("40-60%", 0);
        distribution.put("60-80%", 0);
        distribution.put("80-100%", 0);

        List<Course> courses = courseRepository.findByTeacher(teacher);

        for (Course course : courses) {
            List<Quiz> quizzes = quizRepository.findByCourse(course);

            for (Quiz quiz : quizzes) {
                if (quiz.getScore() != null) {
                    double score = quiz.getScore();

                    if (score < 20) {
                        distribution.put("0-20%", distribution.get("0-20%") + 1);
                    } else if (score < 40) {
                        distribution.put("20-40%", distribution.get("20-40%") + 1);
                    } else if (score < 60) {
                        distribution.put("40-60%", distribution.get("40-60%") + 1);
                    } else if (score < 80) {
                        distribution.put("60-80%", distribution.get("60-80%") + 1);
                    } else {
                        distribution.put("80-100%", distribution.get("80-100%") + 1);
                    }
                }
            }
        }

        return distribution;
    }

    /**
     * Get at-risk students across all teacher's courses
     * Students with average score < 60% or very few quiz attempts
     */
    public List<StudentRiskProfile> getAtRiskStudents(User teacher) {
        List<StudentRiskProfile> atRiskStudents = new ArrayList<>();
        List<Course> courses = courseRepository.findByTeacher(teacher);

        for (Course course : courses) {
            // Get all students enrolled in this course
            List<User> students = enrollmentService.getEnrolledStudents(course.getId()).stream()
                    .map(enrollment -> enrollment.getStudent())
                    .collect(Collectors.toList());

            for (User student : students) {
                // Get all quizzes for this student in this course
                List<Quiz> studentQuizzes = quizRepository.findByStudentAndCourse(student, course);

                if (!studentQuizzes.isEmpty()) {
                    // Calculate average score
                    double avgScore = studentQuizzes.stream()
                            .filter(q -> q.getScore() != null)
                            .mapToDouble(Quiz::getScore)
                            .average()
                            .orElse(0.0);

                    int quizCount = studentQuizzes.size();

                    // Flag as at-risk if average < 60% or very few attempts
                    if (avgScore < 60 || (quizCount < 2 && avgScore < 70)) {
                        StudentRiskProfile profile = new StudentRiskProfile(
                                student.getFullName() != null ? student.getFullName() : student.getUsername(),
                                course.getTitle(),
                                avgScore,
                                quizCount);
                        atRiskStudents.add(profile);
                    }
                }
            }
        }

        // Sort by risk level (HIGH first) then by average score (lowest first)
        atRiskStudents.sort((a, b) -> {
            int riskCompare = getRiskPriority(a.getRiskLevel()) - getRiskPriority(b.getRiskLevel());
            if (riskCompare != 0)
                return riskCompare;
            return Double.compare(a.getAverageScore(), b.getAverageScore());
        });

        return atRiskStudents.stream().limit(10).collect(Collectors.toList());
    }

    private int getRiskPriority(String riskLevel) {
        return switch (riskLevel) {
            case "HIGH" -> 1;
            case "MEDIUM" -> 2;
            case "LOW" -> 3;
            default -> 4;
        };
    }

    /**
     * Note: Since we don't track individual question attempts,
     * this is a placeholder that returns empty list.
     * To implement properly, we'd need a QuestionAttempt entity.
     */
    public List<QuestionStats> getHardestQuestions(User teacher, int limit) {
        // Placeholder - would need QuestionAttempt tracking
        return new ArrayList<>();
    }
}
