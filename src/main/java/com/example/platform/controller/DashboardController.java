package com.example.platform.controller;

import com.example.platform.model.User;
import com.example.platform.model.Role;
import com.example.platform.service.UserService;
import com.example.platform.service.DashboardService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final UserService userService;
    private final com.example.platform.repository.StudentMasteryRepository masteryRepository;
    private final com.example.platform.service.EnrollmentService enrollmentService;
    private final com.example.platform.service.CourseService courseService;
    private final com.example.platform.repository.QuizRepository quizRepository;
    private final com.example.platform.repository.QuizFeedbackRepository quizFeedbackRepository;
    private final DashboardService dashboardService;

    public DashboardController(UserService userService,
            com.example.platform.repository.StudentMasteryRepository masteryRepository,
            com.example.platform.service.EnrollmentService enrollmentService,
            com.example.platform.repository.QuizRepository quizRepository,
            com.example.platform.service.CourseService courseService,
            com.example.platform.repository.QuizFeedbackRepository quizFeedbackRepository,
            DashboardService dashboardService) {
        this.userService = userService;
        this.masteryRepository = masteryRepository;
        this.enrollmentService = enrollmentService;
        this.quizRepository = quizRepository;
        this.courseService = courseService;
        this.quizFeedbackRepository = quizFeedbackRepository;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public String dashboard(org.springframework.ui.Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userService.findByUsername(username).orElseThrow();

        if (user.getRole() == Role.ROLE_ADMIN) {
            return "redirect:/admin/dashboard";
        } else if (user.getRole() == Role.ROLE_TEACHER) {
            return "redirect:/teacher/dashboard";
        } else {
            // Student Dashboard Logic
            // 1. Mastery
            java.util.List<com.example.platform.model.StudentMastery> masteryList = masteryRepository
                    .findByStudent(user);

            // 2. Enrolled Courses
            java.util.List<com.example.platform.model.Course> courses = enrollmentService
                    .getEnrolledCourses(user.getId());

            // 3. Recent Quizzes
            java.util.List<com.example.platform.model.Quiz> recentQuizzes = quizRepository.findByStudent(user);

            // 4. Low-Scoring Quizzes (Areas to Improve)
            java.util.List<com.example.platform.model.Quiz> lowScoringQuizzes = quizRepository
                    .findByStudentAndScoreLessThanOrderByCreatedAtDesc(user, 60.0);
            // Limit to 5 most recent
            if (lowScoringQuizzes.size() > 5) {
                lowScoringQuizzes = lowScoringQuizzes.subList(0, 5);
            }

            // Fetch feedback for low-scoring quizzes
            java.util.Map<Long, com.example.platform.model.QuizFeedback> feedbackMap = new java.util.HashMap<>();
            for (com.example.platform.model.Quiz quiz : lowScoringQuizzes) {
                quizFeedbackRepository.findByQuiz(quiz)
                        .ifPresent(feedback -> feedbackMap.put(quiz.getId(), feedback));
            }

            model.addAttribute("user", user);
            model.addAttribute("masteryList", masteryList);
            model.addAttribute("courses", courses);
            model.addAttribute("recentQuizzes", recentQuizzes);
            model.addAttribute("lowScoringQuizzes", lowScoringQuizzes);
            model.addAttribute("quizFeedbackMap", feedbackMap);

            return "student/dashboard";
        }
    }

    @GetMapping("/teacher/dashboard")
    public String teacherDashboard(org.springframework.ui.Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User teacher = userService.findByUsername(auth.getName()).orElseThrow();

        // Fetch courses (assuming sorted by ID desc or created date if implemented,
        // otherwise just list)
        java.util.List<com.example.platform.model.Course> courses = courseService.getCoursesByTeacher(teacher);

        // Calculate Stats
        int totalCourses = courses.size();
        int totalStudents = 0;
        double totalQuizScoreSum = 0;
        int totalQuizzesCount = 0;

        for (com.example.platform.model.Course course : courses) {
            // Students
            var enrollments = enrollmentService.getEnrolledStudents(course.getId());
            totalStudents += enrollments.size();

            // Quizzes Average
            var quizzes = quizRepository.findByCourse(course);
            for (var quiz : quizzes) {
                if (quiz.getScore() != null) {
                    totalQuizScoreSum += quiz.getScore();
                    totalQuizzesCount++;
                }
            }
        }

        double averageScore = (totalQuizzesCount > 0) ? (totalQuizScoreSum / totalQuizzesCount) : 0.0;

        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("totalCourses", totalCourses);
        stats.put("totalStudents", totalStudents);
        stats.put("averageScore", String.format("%.1f", averageScore));

        // Recent courses (just take top 5 if list is large, for now just passing all or
        // sublist)
        java.util.List<com.example.platform.model.Course> recentCourses = courses.size() > 5
                ? courses.subList(0, 5)
                : courses;

        // Performance Distribution
        java.util.Map<String, Integer> performanceDistribution = dashboardService
                .getPerformanceDistribution(teacher);

        // At-Risk Students
        java.util.List<com.example.platform.dto.StudentRiskProfile> atRiskStudents = dashboardService
                .getAtRiskStudents(teacher);

        model.addAttribute("user", teacher);
        model.addAttribute("stats", stats);
        model.addAttribute("recentCourses", recentCourses);
        model.addAttribute("performanceDistribution", performanceDistribution);
        model.addAttribute("atRiskStudents", atRiskStudents);

        return "teacher/dashboard";
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }
}
