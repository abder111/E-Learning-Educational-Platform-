package com.example.platform.dto;

public class QuestionStats {
    private String questionText;
    private String courseName;
    private int totalAttempts;
    private int correctAttempts;
    private double successRate;

    public QuestionStats(String questionText, String courseName, int totalAttempts, int correctAttempts) {
        this.questionText = questionText;
        this.courseName = courseName;
        this.totalAttempts = totalAttempts;
        this.correctAttempts = correctAttempts;
        this.successRate = totalAttempts > 0 ? (double) correctAttempts / totalAttempts * 100 : 0.0;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public int getTotalAttempts() {
        return totalAttempts;
    }

    public void setTotalAttempts(int totalAttempts) {
        this.totalAttempts = totalAttempts;
    }

    public int getCorrectAttempts() {
        return correctAttempts;
    }

    public void setCorrectAttempts(int correctAttempts) {
        this.correctAttempts = correctAttempts;
    }

    public double getSuccessRate() {
        return successRate;
    }

    public void setSuccessRate(double successRate) {
        this.successRate = successRate;
    }
}
