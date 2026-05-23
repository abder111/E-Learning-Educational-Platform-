package com.example.platform.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "student_mastery", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "student_id", "course_id", "concept_tag" })
})
public class StudentMastery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(name = "concept_tag", nullable = false)
    private String conceptTag;

    @Column(name = "mastery_score", nullable = false)
    private Double masteryScore; // 0.0 to 1.0

    @Column(name = "last_updated", nullable = false)
    private LocalDateTime lastUpdated;

    public StudentMastery() {
    }

    public StudentMastery(User student, Course course, String conceptTag, Double masteryScore) {
        this.student = student;
        this.course = course;
        this.conceptTag = conceptTag;
        this.masteryScore = masteryScore;
        this.lastUpdated = LocalDateTime.now();
    }

    @PreUpdate
    @PrePersist
    protected void onUpdate() {
        lastUpdated = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getStudent() {
        return student;
    }

    public void setStudent(User student) {
        this.student = student;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public String getConceptTag() {
        return conceptTag;
    }

    public void setConceptTag(String conceptTag) {
        this.conceptTag = conceptTag;
    }

    public Double getMasteryScore() {
        return masteryScore;
    }

    public void setMasteryScore(Double masteryScore) {
        this.masteryScore = masteryScore;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
}
