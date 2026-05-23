package com.example.platform.controller;

import com.example.platform.model.Course;
import com.example.platform.model.Discussion;
import com.example.platform.model.User;
import com.example.platform.service.CourseService;
import com.example.platform.service.DiscussionService;
import com.example.platform.service.EnrollmentService;
import com.example.platform.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/course/{courseId}/discussions")
public class DiscussionController {

    private final DiscussionService discussionService;
    private final UserService userService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;

    public DiscussionController(DiscussionService discussionService, UserService userService,
            CourseService courseService, EnrollmentService enrollmentService) {
        this.discussionService = discussionService;
        this.userService = userService;
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
    }

    @GetMapping
    public String listDiscussions(@PathVariable Long courseId, Model model, Principal principal) {
        User user = userService.findByUsername(principal.getName()).orElseThrow();
        validateAccess(user, courseId);

        Course course = courseService.getCourseById(courseId);
        List<Discussion> discussions = discussionService.getDiscussionsByCourse(courseId);

        model.addAttribute("course", course);
        model.addAttribute("discussions", discussions);
        return "discussion/list";
    }

    @GetMapping("/create")
    public String createDiscussionForm(@PathVariable Long courseId, Model model, Principal principal) {
        User user = userService.findByUsername(principal.getName()).orElseThrow();
        validateAccess(user, courseId);

        model.addAttribute("course", courseService.getCourseById(courseId));
        model.addAttribute("discussion", new Discussion());
        return "discussion/form";
    }

    @PostMapping("/create")
    public String createDiscussion(@PathVariable Long courseId, @ModelAttribute Discussion discussion,
            Principal principal) {
        User user = userService.findByUsername(principal.getName()).orElseThrow();
        validateAccess(user, courseId);

        discussionService.createDiscussion(courseId, discussion.getTitle(), discussion.getContent(), user);
        return "redirect:/course/" + courseId + "/discussions";
    }

    @GetMapping("/{discussionId}")
    public String viewDiscussion(@PathVariable Long courseId, @PathVariable Long discussionId, Model model,
            Principal principal) {
        User user = userService.findByUsername(principal.getName()).orElseThrow();
        validateAccess(user, courseId);

        Discussion discussion = discussionService.getDiscussionById(discussionId);
        model.addAttribute("course", courseService.getCourseById(courseId));
        model.addAttribute("discussion", discussion);
        return "discussion/view";
    }

    @PostMapping("/{discussionId}/comment")
    public String addComment(@PathVariable Long courseId, @PathVariable Long discussionId, @RequestParam String content,
            Principal principal) {
        User user = userService.findByUsername(principal.getName()).orElseThrow();
        validateAccess(user, courseId);

        discussionService.addComment(discussionId, content, user);
        return "redirect:/course/" + courseId + "/discussions/" + discussionId;
    }

    private void validateAccess(User user, Long courseId) {
        // Allow if teacher owner OR enrolled student
        Course course = courseService.getCourseById(courseId);
        boolean isTeacher = course.getTeacher().getId().equals(user.getId());
        boolean isEnrolled = enrollmentService.isEnrolled(user.getId(), courseId);

        if (!isTeacher && !isEnrolled) {
            throw new RuntimeException("Unauthorized access to course discussions");
        }
    }
}
