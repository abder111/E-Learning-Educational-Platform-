package com.example.platform.service;

import com.example.platform.model.Course;
import com.example.platform.model.Enrollment;
import com.example.platform.model.User;
import com.example.platform.repository.CourseRepository;
import com.example.platform.repository.EnrollmentRepository;
import com.example.platform.repository.UserRepository;
import com.example.platform.model.Role;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    public EnrollmentService(EnrollmentRepository enrollmentRepository, CourseRepository courseRepository,
            UserRepository userRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void enroll(Long userId, Long courseId) {
        User student = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        Course course = courseRepository.findById(courseId).orElseThrow(() -> new RuntimeException("Course not found"));

        if (enrollmentRepository.existsByStudentAndCourse(student, course)) {
            throw new RuntimeException("Already enrolled");
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollmentRepository.save(enrollment);
    }

    public List<Course> getEnrolledCourses(Long userId) {
        User student = userRepository.findById(userId).orElseThrow();
        return enrollmentRepository.findByStudent(student).stream()
                .map(Enrollment::getCourse)
                .collect(Collectors.toList());
    }

    public List<Enrollment> getEnrolledStudents(Long courseId) {
        Course course = courseRepository.findById(courseId).orElseThrow();
        return enrollmentRepository.findByCourse(course);
    }

    public boolean isEnrolled(Long userId, Long courseId) {
        User student = userRepository.findById(userId).orElseThrow();
        Course course = courseRepository.findById(courseId).orElseThrow();
        return enrollmentRepository.existsByStudentAndCourse(student, course);
    }

    @Transactional
    public void validateEnrollment(Long userId, Long courseId) {
        User student = userRepository.findById(userId).orElseThrow();
        List<Enrollment> enrollments = enrollmentRepository.findByStudent(student);
        for (Enrollment e : enrollments) {
            if (e.getCourse().getId().equals(courseId)) {
                e.setValidated(true);
                enrollmentRepository.save(e);
                return;
            }
        }
    }

    public List<Enrollment> findAll() {
        return enrollmentRepository.findAll();
    }

    @Transactional
    public void unenroll(Long userId, Long courseId) {
        User student = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        Course course = courseRepository.findById(courseId).orElseThrow(() -> new RuntimeException("Course not found"));

        Enrollment enrollment = enrollmentRepository.findByStudentAndCourse(student, course)
                .orElseThrow(() -> new RuntimeException("Enrollment not found"));

        enrollmentRepository.delete(enrollment);
    }

    public List<User> getAvailableStudentsForCourse(Long courseId) {
        Course course = courseRepository.findById(courseId).orElseThrow(() -> new RuntimeException("Course not found"));
        List<User> allStudents = userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.ROLE_STUDENT)
                .collect(Collectors.toList());

        List<User> enrolledStudents = enrollmentRepository.findByCourse(course).stream()
                .map(Enrollment::getStudent)
                .collect(Collectors.toList());

        allStudents.removeAll(enrolledStudents);
        return allStudents;
    }
}
