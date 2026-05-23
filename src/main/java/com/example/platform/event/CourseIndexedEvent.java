package com.example.platform.event;

import org.springframework.context.ApplicationEvent;

public class CourseIndexedEvent extends ApplicationEvent {

    private final Long courseId;

    public CourseIndexedEvent(Object source, Long courseId) {
        super(source);
        this.courseId = courseId;
    }

    public Long getCourseId() {
        return courseId;
    }
}
