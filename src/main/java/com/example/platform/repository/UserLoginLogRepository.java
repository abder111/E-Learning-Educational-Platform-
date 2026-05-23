package com.example.platform.repository;

import com.example.platform.model.UserLoginLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UserLoginLogRepository extends JpaRepository<UserLoginLog, Long> {
    List<UserLoginLog> findAllByOrderByTimestampDesc();
}
