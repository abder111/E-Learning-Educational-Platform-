package com.example.platform.dto;

public class StudentRiskProfile {
    private String studentName;
    private String courseName;
    private double averageScore;
    private int quizzesTaken;
    private String riskLevel; // "HIGH", "MEDIUM", "LOW"
    private String reason;

    public StudentRiskProfile(String studentName, String courseName, double averageScore, int quizzesTaken) {
        this.studentName = studentName;
        this.courseName = courseName;
        this.averageScore = averageScore;
        this.quizzesTaken = quizzesTaken;

        // Determine risk level
        if (averageScore < 40) {
            this.riskLevel = "HIGH";
            this.reason = "Very low average score";
        } else if (averageScore < 60) {
            this.riskLevel = "MEDIUM";
            this.reason = "Below passing threshold";
        } else {
            this.riskLevel = "LOW";
            this.reason = "Performing adequately";
        }
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public double getAverageScore() {
        return averageScore;
    }

    public void setAverageScore(double averageScore) {
        this.averageScore = averageScore;
    }

    public int getQuizzesTaken() {
        return quizzesTaken;
    }

    public void setQuizzesTaken(int quizzesTaken) {
        this.quizzesTaken = quizzesTaken;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
