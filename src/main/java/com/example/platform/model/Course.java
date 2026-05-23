package com.example.platform.model;

import jakarta.persistence.*;

@Entity
@Table(name = "courses")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(columnDefinition = "TEXT")
    private String roadmapMarkdown; // Stores Mermaid.js graph

    private boolean published;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id")
    private User teacher;

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL)
    private java.util.List<Flashcard> flashcards;

    public Course() {
    }

    public Course(Long id, String title, String content, boolean published, User teacher) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.published = published;
        this.teacher = teacher;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public boolean isPublished() {
        return published;
    }

    public void setPublished(boolean published) {
        this.published = published;
    }

    public User getTeacher() {
        return teacher;
    }

    public void setTeacher(User teacher) {
        this.teacher = teacher;
    }

    public String getRoadmapMarkdown() {
        return roadmapMarkdown;
    }

    public void setRoadmapMarkdown(String roadmapMarkdown) {
        this.roadmapMarkdown = roadmapMarkdown;
    }

    public java.util.List<Flashcard> getFlashcards() {
        return flashcards;
    }

    public void setFlashcards(java.util.List<Flashcard> flashcards) {
        this.flashcards = flashcards;
    }

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    private java.util.List<Resource> resources = new java.util.ArrayList<>();

    public java.util.List<Resource> getResources() {
        return resources;
    }

    public void setResources(java.util.List<Resource> resources) {
        this.resources = resources;
    }
}
