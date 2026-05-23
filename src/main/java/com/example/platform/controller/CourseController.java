package com.example.platform.controller;

import com.example.platform.model.Course;
import com.example.platform.model.User;
import com.example.platform.service.CourseService;
import com.example.platform.service.EnrollmentService;
import com.example.platform.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@Controller
public class CourseController {

    private final CourseService courseService;
    private final UserService userService;
    private final EnrollmentService enrollmentService;
    private final com.example.platform.repository.QuizRepository quizRepository;
    private final com.example.platform.service.MarkdownService markdownService;
    private final com.example.platform.service.FileStorageService fileStorageService;
    private final com.example.platform.service.DocumentParserService documentParserService;
    private final com.example.platform.ai.RAGEngine ragEngine;

    public CourseController(CourseService courseService, UserService userService, EnrollmentService enrollmentService,
            com.example.platform.repository.QuizRepository quizRepository,
            com.example.platform.service.MarkdownService markdownService,
            com.example.platform.service.FileStorageService fileStorageService,
            com.example.platform.service.DocumentParserService documentParserService,
            com.example.platform.ai.RAGEngine ragEngine) {
        this.courseService = courseService;
        this.userService = userService;
        this.enrollmentService = enrollmentService;
        this.quizRepository = quizRepository;
        this.markdownService = markdownService;
        this.fileStorageService = fileStorageService;
        this.documentParserService = documentParserService;
        this.ragEngine = ragEngine;
    }

    // Teacher Endpoints
    @GetMapping("/teacher/courses")
    public String listTeacherCourses(Model model, Principal principal) {
        User teacher = userService.findByUsername(principal.getName()).orElseThrow();
        List<Course> courses = courseService.getCoursesByTeacher(teacher);
        model.addAttribute("courses", courses);
        return "course/teacher_list";
    }

    @GetMapping("/teacher/courses/create")
    public String createCourseForm(Model model) {
        model.addAttribute("course", new Course());
        model.addAttribute("isEdit", false);
        return "course/edit"; // Reuse edit template for creation
    }

    @PostMapping("/teacher/courses/create")
    public String createCourse(@ModelAttribute Course course,
            @RequestParam(value = "files", required = false) org.springframework.web.multipart.MultipartFile[] files,
            Principal principal) {
        User teacher = userService.findByUsername(principal.getName()).orElseThrow();
        Course created = courseService.createCourse(course.getTitle(), course.getContent(), teacher);

        if (files != null) {
            for (org.springframework.web.multipart.MultipartFile file : files) {
                if (!file.isEmpty()) {
                    processAndAddResource(created.getId(), file);
                }
            }
        }

        return "redirect:/teacher/courses/" + created.getId() + "/edit";
    }

    @GetMapping("/teacher/courses/{id}/edit")
    public String editCourseForm(@PathVariable Long id, Model model, Principal principal) {
        User teacher = userService.findByUsername(principal.getName()).orElseThrow();
        Course course = courseService.getCourseById(id);

        if (!course.getTeacher().getId().equals(teacher.getId())) {
            return "redirect:/teacher/courses?error=unauthorized";
        }

        model.addAttribute("course", course);
        model.addAttribute("isEdit", true);
        return "course/edit";
    }

    @PostMapping("/teacher/courses/{id}/update")
    public String updateCourse(@PathVariable Long id, @ModelAttribute Course course, Principal principal) {
        User teacher = userService.findByUsername(principal.getName()).orElseThrow();
        Course existing = courseService.getCourseById(id);

        if (!existing.getTeacher().getId().equals(teacher.getId())) {
            return "redirect:/teacher/courses?error=unauthorized";
        }

        courseService.updateCourse(id, course.getTitle(), course.getContent());
        return "redirect:/teacher/courses/" + id + "/edit?success";
    }

    @PostMapping("/teacher/courses/{id}/resources/upload")
    @ResponseBody
    public org.springframework.http.ResponseEntity<?> uploadResource(@PathVariable Long id,
            @RequestParam("file") org.springframework.web.multipart.MultipartFile file) {
        try {
            String fileUrl = processAndAddResource(id, file);
            return org.springframework.http.ResponseEntity.ok().body("{\"url\": \"" + fileUrl + "\"}");
        } catch (Exception e) {
            return org.springframework.http.ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    private String processAndAddResource(Long courseId, org.springframework.web.multipart.MultipartFile file) {
        try {
            String fileUrl = fileStorageService.store(file);
            String fileType = determineFileType(file.getOriginalFilename());
            courseService.addResource(courseId, file.getOriginalFilename(), fileUrl, fileType);

            // AI Indexing
            try {
                String extractedText = documentParserService.parseDocument(file);
                if (extractedText != null && !extractedText.isBlank()) {
                    ragEngine.addDocument(courseId, extractedText);
                }
            } catch (Exception e) {
                System.err.println("Failed to index document: " + e.getMessage());
                // Don't fail the upload just because indexing failed
            }

            return fileUrl;
        } catch (Exception e) {
            throw new RuntimeException("Failed to process resource: " + e.getMessage());
        }
    }

    @PostMapping("/teacher/courses/{id}/resources/delete")
    @ResponseBody
    public org.springframework.http.ResponseEntity<?> deleteResource(@RequestParam("resourceId") Long resourceId) {
        courseService.removeResource(resourceId);
        return org.springframework.http.ResponseEntity.ok().build();
    }

    private String determineFileType(String filename) {
        String lower = filename.toLowerCase();
        if (lower.endsWith(".pdf"))
            return "PDF";
        if (lower.endsWith(".doc") || lower.endsWith(".docx"))
            return "WORD";
        if (lower.endsWith(".xls") || lower.endsWith(".xlsx"))
            return "EXCEL";
        if (lower.endsWith(".ppt") || lower.endsWith(".pptx"))
            return "PPT";
        return "FILE";
    }

    @PostMapping("/teacher/courses/{id}/publish")
    public String publishCourse(@PathVariable Long id) {
        courseService.publishCourse(id);
        return "redirect:/teacher/courses";
    }

    @GetMapping("/teacher/courses/{id}/analytics")
    public String courseAnalytics(@PathVariable Long id, Model model, Principal principal) {
        User teacher = userService.findByUsername(principal.getName()).orElseThrow();
        Course course = courseService.getCourseById(id);

        // Security check: ensure teacher owns course
        if (!course.getTeacher().getId().equals(teacher.getId())) {
            return "redirect:/teacher/courses?error=unauthorized";
        }

        List<com.example.platform.model.Quiz> quizzes = quizRepository.findByCourse(course);
        model.addAttribute("course", course);
        model.addAttribute("quizzes", quizzes);

        // Calculate average
        double avg = quizzes.stream().filter(q -> q.getScore() != null)
                .mapToDouble(com.example.platform.model.Quiz::getScore).average().orElse(0.0);
        model.addAttribute("averageScore", avg);

        return "course/analytics";
    }

    @GetMapping("/teacher/courses/{id}/students")
    public String listCourseStudents(@PathVariable Long id, Model model, Principal principal) {
        User teacher = userService.findByUsername(principal.getName()).orElseThrow();
        Course course = courseService.getCourseById(id);

        if (!course.getTeacher().getId().equals(teacher.getId())) {
            return "redirect:/teacher/courses?error=unauthorized";
        }

        List<com.example.platform.model.Enrollment> enrollments = enrollmentService.getEnrolledStudents(id);
        List<User> availableStudents = enrollmentService.getAvailableStudentsForCourse(id);

        model.addAttribute("course", course);
        model.addAttribute("enrollments", enrollments);
        model.addAttribute("availableStudents", availableStudents);
        return "course/students";
    }

    @PostMapping("/teacher/courses/{id}/students/enroll")
    public String enrollStudent(@PathVariable Long id, @RequestParam Long studentId, Principal principal) {
        User teacher = userService.findByUsername(principal.getName()).orElseThrow();
        Course course = courseService.getCourseById(id);

        if (!course.getTeacher().getId().equals(teacher.getId())) {
            return "redirect:/teacher/courses?error=unauthorized";
        }

        enrollmentService.enroll(studentId, id);
        return "redirect:/teacher/courses/" + id + "/students?success=enrolled";
    }

    @PostMapping("/teacher/courses/{id}/students/unenroll")
    public String unenrollStudent(@PathVariable Long id, @RequestParam Long studentId, Principal principal) {
        User teacher = userService.findByUsername(principal.getName()).orElseThrow();
        Course course = courseService.getCourseById(id);

        if (!course.getTeacher().getId().equals(teacher.getId())) {
            return "redirect:/teacher/courses?error=unauthorized";
        }

        enrollmentService.unenroll(studentId, id);
        return "redirect:/teacher/courses/" + id + "/students?success=unenrolled";
    }

    // Student Endpoints
    @GetMapping("/student/courses")
    public String listStudentCourses(Model model, Principal principal) {
        User student = userService.findByUsername(principal.getName()).orElseThrow();
        List<Course> enrolledCourses = enrollmentService.getEnrolledCourses(student.getId());

        model.addAttribute("enrolledCourses", enrolledCourses);
        return "course/student_list";
    }

    @GetMapping("/student/courses/{id}")
    public String viewCourse(@PathVariable Long id, Model model, Principal principal) {
        User user = userService.findByUsername(principal.getName()).orElseThrow();
        Course course = courseService.getCourseById(id);

        // Security check: must be enrolled OR be the teacher who owns the course
        boolean isTeacherOwner = course.getTeacher().getId().equals(user.getId());
        boolean isEnrolled = enrollmentService.isEnrolled(user.getId(), id);

        if (!isTeacherOwner && !isEnrolled) {
            return "redirect:/student/courses?error=unauthorized";
        }

        model.addAttribute("course", course);
        model.addAttribute("isTeacherPreview", isTeacherOwner);
        // Convert markdown to HTML
        String htmlContent = markdownService.toHtml(course.getContent());
        model.addAttribute("htmlContent", htmlContent);
        return "course/details";
    }

    @GetMapping("/student/grades")
    public String listStudentGrades(Model model, Principal principal) {
        User student = userService.findByUsername(principal.getName()).orElseThrow();
        List<com.example.platform.model.Quiz> quizzes = quizRepository.findByStudent(student);
        model.addAttribute("quizzes", quizzes);
        return "student/grades";
    }

    @GetMapping("/uploads/{filename:.+}")
    @ResponseBody
    public org.springframework.http.ResponseEntity<org.springframework.core.io.Resource> serveFile(
            @PathVariable String filename) {
        try {
            org.springframework.core.io.Resource file = fileStorageService.loadAsResource(filename);

            // Clean filename to remove UUID prefix for the user's download
            String cleanName = filename;
            if (filename.contains("_")) {
                cleanName = filename.substring(filename.indexOf("_") + 1);
            }

            return org.springframework.http.ResponseEntity.ok()
                    .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + cleanName + "\"")
                    .contentType(org.springframework.http.MediaType.APPLICATION_OCTET_STREAM)
                    .body(file);
        } catch (Exception e) {
            return org.springframework.http.ResponseEntity.notFound().build();
        }
    }
}
