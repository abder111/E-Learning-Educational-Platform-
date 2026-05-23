package com.example.platform.service;

import com.example.platform.model.User;
import com.example.platform.model.UserAchievement;
import com.example.platform.repository.UserAchievementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GamificationService {

    private final UserAchievementRepository achievementRepository;
    private final NotificationService notificationService;

    public GamificationService(UserAchievementRepository achievementRepository,
            NotificationService notificationService) {
        this.achievementRepository = achievementRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public void checkQuizAchievement(User user, int score) {
        if (score == 100) {
            unlockBadge(user, "QUIZ_MASTER", "Scored 100% on a quiz", "🎯");
        }
    }

    @Transactional
    public void checkCourseCompletion(User user) {
        // Logic to track how many courses completed could go here
        // For now, just award a badge for completing valid action
        unlockBadge(user, "DEDICATED_LEARNER", "Completed a course module", "📚");
    }

    private void unlockBadge(User user, String badgeName, String description, String icon) {
        if (!achievementRepository.existsByUserAndBadgeName(user, badgeName)) {
            UserAchievement achievement = new UserAchievement(user, badgeName, description, icon);
            achievementRepository.save(achievement);

            // Notify User
            notificationService.sendNotification(
                    user,
                    "Achievement Unlocked: " + badgeName.replace("_", " "),
                    "/profile");
        }
    }
}
