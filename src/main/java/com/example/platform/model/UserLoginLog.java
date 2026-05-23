package com.example.platform.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class UserLoginLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    private LocalDateTime timestamp;

    private String ipAddress;

    public UserLoginLog() {
    }

    public UserLoginLog(User user, LocalDateTime timestamp, String ipAddress) {
        this.user = user;
        this.timestamp = timestamp;
        this.ipAddress = ipAddress;
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }
}
