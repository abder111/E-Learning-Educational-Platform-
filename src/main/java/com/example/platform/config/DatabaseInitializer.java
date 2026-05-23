package com.example.platform.config;

import com.example.platform.model.Course;
import com.example.platform.repository.CourseRepository;
import com.example.platform.ai.RAGEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DatabaseInitializer implements ApplicationListener<ApplicationReadyEvent> {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseInitializer.class);

    private final CourseRepository courseRepository;
    private final RAGEngine ragEngine;

    public DatabaseInitializer(CourseRepository courseRepository, RAGEngine ragEngine) {
        this.courseRepository = courseRepository;
        this.ragEngine = ragEngine;
    }

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        logger.info("Initializing RAG Engine with existing course content...");
        List<Course> courses = courseRepository.findAll();
        int count = 0;
        for (Course course : courses) {
            if (course.getContent() != null && !course.getContent().isEmpty()) {
                ragEngine.ingest(course.getId(), course.getContent());
                count++;
            }
        }
        logger.info("RAG Initialization complete. Indexed {} courses.", count);
    }
}
