package com.example.platform.repository;

import com.example.platform.model.Quiz;
import com.example.platform.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface QuizRepository extends JpaRepository<Quiz, Long> {
    List<Quiz> findByStudent(User student);

    List<Quiz> findByStudentAndCourse(User student, com.example.platform.model.Course course);

    List<Quiz> findByCourse(com.example.platform.model.Course course);

    List<Quiz> findByStudentAndScoreLessThanOrderByCreatedAtDesc(User student, Double score);
}
