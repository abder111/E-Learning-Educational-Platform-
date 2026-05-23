package com.example.platform.repository;

import com.example.platform.model.Course;
import com.example.platform.model.Enrollment;
import com.example.platform.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    List<Enrollment> findByStudent(User student);

    boolean existsByStudentAndCourse(User student, Course course);

    List<Enrollment> findByCourse(Course course);

    Optional<Enrollment> findByStudentAndCourse(User student, Course course);
}
