package com.example.platform.service;

import com.example.platform.ai.RAGEngine;
import com.example.platform.model.Course;
import com.example.platform.model.User;
import com.example.platform.repository.CourseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final RAGEngine ragEngine;
    private final com.example.platform.repository.ResourceRepository resourceRepository;

    public CourseService(CourseRepository courseRepository, RAGEngine ragEngine,
            com.example.platform.repository.ResourceRepository resourceRepository) {
        this.courseRepository = courseRepository;
        this.ragEngine = ragEngine;
        this.resourceRepository = resourceRepository;
    }

    @Transactional
    public Course createCourse(String title, String content, User teacher) {
        Course course = new Course();
        course.setTitle(title);
        course.setContent(content);
        course.setTeacher(teacher);
        course.setPublished(false);
        Course saved = courseRepository.save(course);

        // Ingest content into RAG Engine
        ragEngine.ingest(saved.getId(), content);

        return saved;
    }

    @Transactional
    public Course updateCourse(Long courseId, String title, String content) {
        Course course = getCourseById(courseId);
        course.setTitle(title);
        course.setContent(content);
        Course saved = courseRepository.save(course);

        // Update RAG
        ragEngine.ingest(saved.getId(), content);

        return saved;
    }

    @Transactional
    public void addResource(Long courseId, String fileName, String fileUrl, String fileType) {
        Course course = getCourseById(courseId);
        com.example.platform.model.Resource resource = new com.example.platform.model.Resource(fileName, fileUrl,
                fileType, course);
        resourceRepository.save(resource);
    }

    @Transactional
    public void removeResource(Long resourceId) {
        resourceRepository.deleteById(resourceId);
    }

    public List<Course> getCoursesByTeacher(User teacher) {
        return courseRepository.findByTeacher(teacher);
    }

    public List<Course> getAllPublishedCourses() {
        return courseRepository.findByPublishedTrue();
    }

    public Course getCourseById(Long id) {
        return courseRepository.findById(id).orElseThrow(() -> new RuntimeException("Course not found"));
    }

    @Transactional
    public void publishCourse(Long courseId) {
        Course course = getCourseById(courseId);
        course.setPublished(true);
        courseRepository.save(course);
    }

    public long count() {
        return courseRepository.count();
    }

    @Transactional
    public void reindexCourse(Long courseId) {
        Course course = getCourseById(courseId);
        String content = (course.getContent() != null && !course.getContent().isEmpty()) ? course.getContent()
                : course.getTitle();
        ragEngine.ingest(course.getId(), content);
    }
}
