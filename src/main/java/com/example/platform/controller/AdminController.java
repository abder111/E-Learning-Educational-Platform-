package com.example.platform.controller;

import com.example.platform.model.User;
import com.example.platform.service.CourseService;
import com.example.platform.service.QuizService;
import com.example.platform.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final CourseService courseService;
    private final QuizService quizService;
    private final com.example.platform.service.EnrollmentService enrollmentService;
    private final com.example.platform.repository.CourseRepository courseRepository;
    private final com.example.platform.repository.UserRepository userRepository;
    private final com.example.platform.service.MarkdownService markdownService;

    public AdminController(UserService userService, CourseService courseService, QuizService quizService,
            com.example.platform.service.EnrollmentService enrollmentService,
            com.example.platform.repository.CourseRepository courseRepository,
            com.example.platform.repository.UserRepository userRepository,

            com.example.platform.service.MarkdownService markdownService,
            com.example.platform.repository.UserLoginLogRepository logRepository) {
        this.userService = userService;
        this.courseService = courseService;
        this.quizService = quizService;
        this.enrollmentService = enrollmentService;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.markdownService = markdownService;
        this.logRepository = logRepository;
    }

    private final com.example.platform.repository.UserLoginLogRepository logRepository;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalUsers", userService.count());
        model.addAttribute("totalCourses", courseService.count());
        model.addAttribute("totalQuizzes", quizService.count());
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String listUsers(Model model) {
        List<User> users = userService.findAll();
        model.addAttribute("users", users);
        return "admin/users";
    }

    @GetMapping("/courses")
    public String listAllCourses(Model model) {
        List<com.example.platform.model.Course> courses = courseRepository.findAll();
        model.addAttribute("courses", courses);
        return "admin/courses";
    }

    @org.springframework.web.bind.annotation.PostMapping("/courses/{id}/delete")
    public String deleteCourse(@org.springframework.web.bind.annotation.PathVariable Long id) {
        courseRepository.deleteById(id);
        return "redirect:/admin/courses?deleted";
    }

    @GetMapping("/courses/create")
    public String createCoursePage(Model model) {
        model.addAttribute("course", new com.example.platform.model.Course());
        return "admin/course_form";
    }

    @org.springframework.web.bind.annotation.PostMapping("/courses/save")
    public String saveCourse(
            @org.springframework.web.bind.annotation.ModelAttribute com.example.platform.model.Course course,
            @org.springframework.security.core.annotation.AuthenticationPrincipal org.springframework.security.core.userdetails.UserDetails userDetails) {
        // Find current user as teacher (simplification for admin doing it)
        User adminUser = userService.findByUsername(userDetails.getUsername()).orElseThrow();

        if (course.getId() == null) {
            courseService.createCourse(course.getTitle(), course.getContent(), adminUser);
        } else {
            courseService.updateCourse(course.getId(), course.getTitle(), course.getContent());
        }
        return "redirect:/admin/courses?saved";
    }

    @GetMapping("/courses/{id}/edit")
    public String editCoursePage(@org.springframework.web.bind.annotation.PathVariable Long id, Model model) {
        com.example.platform.model.Course course = courseRepository.findById(id).orElseThrow();
        model.addAttribute("course", course);
        return "admin/course_form";
    }

    @org.springframework.web.bind.annotation.PostMapping("/users/{id}/delete")
    public String deleteUser(@org.springframework.web.bind.annotation.PathVariable Long id) {
        userRepository.deleteById(id);
        return "redirect:/admin/users?deleted";
    }

    @GetMapping("/enrollments")
    public String listAllEnrollments(Model model) {
        List<com.example.platform.model.Enrollment> enrollments = enrollmentService.findAll();
        model.addAttribute("enrollments", enrollments);
        return "admin/enrollments";
    }

    @GetMapping("/courses/{id}")
    public String viewCourse(@org.springframework.web.bind.annotation.PathVariable Long id, Model model) {
        com.example.platform.model.Course course = courseRepository.findById(id).orElseThrow();
        model.addAttribute("course", course);
        // Convert markdown to HTML
        String htmlContent = markdownService.toHtml(course.getContent());
        model.addAttribute("htmlContent", htmlContent);
        return "admin/course_view";
    }

    @GetMapping("/users/create")
    public String createUserPage(Model model) {
        return "admin/user_create";
    }

    @org.springframework.web.bind.annotation.PostMapping("/users/create")
    public String createUser(@org.springframework.web.bind.annotation.RequestParam String username,
            @org.springframework.web.bind.annotation.RequestParam String password,
            @org.springframework.web.bind.annotation.RequestParam String role,
            Model model) {
        try {
            com.example.platform.model.Role userRole = com.example.platform.model.Role.valueOf(role);
            userService.registerUser(username, password, userRole);
            return "redirect:/admin/users?success";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "admin/user_create";
        }
    }

    @GetMapping("/users/{id}/edit")
    public String editUserPage(@org.springframework.web.bind.annotation.PathVariable Long id, Model model) {
        User user = userRepository.findById(id).orElseThrow();
        model.addAttribute("user", user);
        return "admin/user_form";
    }

    @org.springframework.web.bind.annotation.PostMapping("/users/save")
    public String saveUser(@org.springframework.web.bind.annotation.RequestParam Long id,
            @org.springframework.web.bind.annotation.RequestParam String username,
            @org.springframework.web.bind.annotation.RequestParam String email,
            @org.springframework.web.bind.annotation.RequestParam String role,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String password) {
        userService.updateUserByAdmin(id, username, email, com.example.platform.model.Role.valueOf(role), password);
        return "redirect:/admin/users?saved";
    }

    @GetMapping("/logs")
    public String viewLogs(Model model) {
        model.addAttribute("logs", logRepository.findAllByOrderByTimestampDesc());
        return "admin/logs";
    }

    @org.springframework.web.bind.annotation.PostMapping("/courses/{id}/reindex")
    public String reindexCourse(@org.springframework.web.bind.annotation.PathVariable Long id) {
        courseService.reindexCourse(id);
        return "redirect:/admin/courses?reindexed";
    }
}
