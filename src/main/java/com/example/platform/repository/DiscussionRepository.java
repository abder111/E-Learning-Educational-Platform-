package com.example.platform.repository;

import com.example.platform.model.Course;
import com.example.platform.model.Discussion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DiscussionRepository extends JpaRepository<Discussion, Long> {
    List<Discussion> findByCourseOrderByCreatedAtDesc(Course course);
}
