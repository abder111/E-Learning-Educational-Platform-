package com.example.platform.controller;

import com.example.platform.model.Role;
import com.example.platform.model.User;
import com.example.platform.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.Map;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final UserService userService;
    private final com.example.platform.repository.CourseRepository courseRepository;
    private final com.example.platform.repository.QuizRepository quizRepository;
    private final com.example.platform.service.EnrollmentService enrollmentService;
    private final com.example.platform.repository.UserAchievementRepository achievementRepository;

    public ProfileController(UserService userService,
            com.example.platform.repository.CourseRepository courseRepository,
            com.example.platform.repository.QuizRepository quizRepository,
            com.example.platform.service.EnrollmentService enrollmentService,
            com.example.platform.repository.UserAchievementRepository achievementRepository) {
        this.userService = userService;
        this.courseRepository = courseRepository;
        this.quizRepository = quizRepository;
        this.enrollmentService = enrollmentService;
        this.achievementRepository = achievementRepository;
    }

    @GetMapping
    public String viewProfile(Model model, Principal principal) {
        User user = userService.findByUsername(principal.getName()).orElseThrow();
        model.addAttribute("user", user);

        // Fetch Achievements
        model.addAttribute("achievements", achievementRepository.findByUserOrderByEarnedAtDesc(user));

        // Get basic statistics
        Map<String, Object> stats = userService.getUserStatistics(user.getId());

        // Add role-specific statistics
        if (user.getRole() == Role.ROLE_ADMIN) {
            stats.put("totalUsers", userService.count());
            stats.put("totalCourses", courseRepository.count());
            stats.put("totalQuizzes", quizRepository.count());
        } else if (user.getRole() == Role.ROLE_TEACHER) {
            long coursesCreated = courseRepository.findByTeacher(user).size();
            stats.put("coursesCreated", coursesCreated);

            // Count total students across all courses
            long totalStudents = courseRepository.findByTeacher(user).stream()
                    .mapToLong(course -> enrollmentService.getEnrolledStudents(course.getId()).size())
                    .sum();
            stats.put("totalStudents", totalStudents);

            // Average quiz score for teacher's courses
            double avgScore = quizRepository.findAll().stream()
                    .filter(q -> q.getCourse() != null && q.getCourse().getTeacher().getId().equals(user.getId()))
                    .filter(q -> q.getScore() != null)
                    .mapToDouble(com.example.platform.model.Quiz::getScore)
                    .average()
                    .orElse(0.0);
            stats.put("averageScore", Math.round(avgScore * 10.0) / 10.0);
        } else if (user.getRole() == Role.ROLE_STUDENT) {
            long coursesEnrolled = enrollmentService.getEnrolledCourses(user.getId()).size();
            stats.put("coursesEnrolled", coursesEnrolled);

            long quizzesTaken = quizRepository.findByStudent(user).stream()
                    .filter(q -> q.getScore() != null)
                    .count();
            stats.put("quizzesTaken", quizzesTaken);

            double avgScore = quizRepository.findByStudent(user).stream()
                    .filter(q -> q.getScore() != null)
                    .mapToDouble(com.example.platform.model.Quiz::getScore)
                    .average()
                    .orElse(0.0);
            stats.put("averageScore", Math.round(avgScore * 10.0) / 10.0);
        }

        model.addAttribute("stats", stats);
        return "user/profile";
    }

    @PostMapping("/update")
    public String updateProfile(@RequestParam String username,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String fullName,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        try {
            User currentUser = userService.findByUsername(principal.getName()).orElseThrow();
            userService.updateUserProfile(currentUser.getId(), username, email, fullName);

            // If username changed, redirect to logout
            if (!currentUser.getUsername().equals(username)) {
                redirectAttributes.addFlashAttribute("message", "Username updated. Please login again.");
                return "redirect:/logout";
            }

            redirectAttributes.addFlashAttribute("success", "Profile updated successfully");
            return "redirect:/profile";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/profile";
        }
    }

    @PostMapping("/change-password")
    public String changePassword(@RequestParam String currentPassword,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        try {
            if (!newPassword.equals(confirmPassword)) {
                throw new RuntimeException("New passwords do not match");
            }

            User currentUser = userService.findByUsername(principal.getName()).orElseThrow();
            userService.changePassword(currentUser.getId(), currentPassword, newPassword);

            redirectAttributes.addFlashAttribute("success", "Password changed successfully");
            return "redirect:/profile";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/profile";
        }
    }
}
