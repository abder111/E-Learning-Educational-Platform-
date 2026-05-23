package com.example.platform.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class UserAchievement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    private String badgeName; // e.g., "QUIZ_MASTER", "COURSE_CHAMPION"

    private String description;

    private String icon; // CSS class or emoji

    private LocalDateTime earnedAt = LocalDateTime.now();

    public UserAchievement() {
    }

    public UserAchievement(User user, String badgeName, String description, String icon) {
        this.user = user;
        this.badgeName = badgeName;
        this.description = description;
        this.icon = icon;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getBadgeName() {
        return badgeName;
    }

    public void setBadgeName(String badgeName) {
        this.badgeName = badgeName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public LocalDateTime getEarnedAt() {
        return earnedAt;
    }

    public void setEarnedAt(LocalDateTime earnedAt) {
        this.earnedAt = earnedAt;
    }
}
