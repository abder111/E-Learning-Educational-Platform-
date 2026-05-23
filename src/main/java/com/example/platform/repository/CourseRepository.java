package com.example.platform.repository;

import com.example.platform.model.Course;
import com.example.platform.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByTeacher(User teacher);

    List<Course> findByPublishedTrue();
}
