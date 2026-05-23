package com.example.platform.repository;

import com.example.platform.model.Course;
import com.example.platform.model.StudentMastery;
import com.example.platform.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentMasteryRepository extends JpaRepository<StudentMastery, Long> {

    Optional<StudentMastery> findByStudentAndCourseAndConceptTag(User student, Course course, String conceptTag);

    List<StudentMastery> findByStudentAndCourse(User student, Course course);

    List<StudentMastery> findByStudent(User student);
}
