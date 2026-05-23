package com.example.platform.repository;

import com.example.platform.model.User;
import com.example.platform.model.UserAchievement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UserAchievementRepository extends JpaRepository<UserAchievement, Long> {
    List<UserAchievement> findByUserOrderByEarnedAtDesc(User user);

    boolean existsByUserAndBadgeName(User user, String badgeName);
}
