package com.example.platform.service;

import com.example.platform.model.Comment;
import com.example.platform.model.Course;
import com.example.platform.model.Discussion;
import com.example.platform.model.User;
import com.example.platform.repository.CommentRepository;
import com.example.platform.repository.DiscussionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DiscussionService {

    private final DiscussionRepository discussionRepository;
    private final CommentRepository commentRepository;
    private final CourseService courseService;
    private final NotificationService notificationService;

    public DiscussionService(DiscussionRepository discussionRepository, CommentRepository commentRepository,
            CourseService courseService, NotificationService notificationService) {
        this.discussionRepository = discussionRepository;
        this.commentRepository = commentRepository;
        this.courseService = courseService;
        this.notificationService = notificationService;
    }

    public List<Discussion> getDiscussionsByCourse(Long courseId) {
        Course course = courseService.getCourseById(courseId);
        return discussionRepository.findByCourseOrderByCreatedAtDesc(course);
    }

    public Discussion getDiscussionById(Long id) {
        return discussionRepository.findById(id).orElseThrow(() -> new RuntimeException("Discussion not found"));
    }

    @Transactional
    public Discussion createDiscussion(Long courseId, String title, String content, User author) {
        Course course = courseService.getCourseById(courseId);
        Discussion discussion = new Discussion();
        discussion.setTitle(title);
        discussion.setContent(content);
        discussion.setCourse(course);
        discussion.setAuthor(author);
        discussion.setCreatedAt(LocalDateTime.now());
        return discussionRepository.save(discussion);
    }

    @Transactional
    public Comment addComment(Long discussionId, String content, User author) {
        Discussion discussion = getDiscussionById(discussionId);
        Comment comment = new Comment();
        comment.setContent(content);
        comment.setDiscussion(discussion);
        comment.setAuthor(author);
        comment.setCreatedAt(LocalDateTime.now());
        Comment savedComment = commentRepository.save(comment);

        // Notify Discussion Author
        if (!discussion.getAuthor().getId().equals(author.getId())) {
            notificationService.sendNotification(
                    discussion.getAuthor(),
                    "New comment on: " + discussion.getTitle(),
                    "/course/" + discussion.getCourse().getId() + "/discussions/" + discussion.getId());
        }

        return savedComment;
    }
}
