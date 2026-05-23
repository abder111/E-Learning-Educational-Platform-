package com.example.platform.config;

import com.example.platform.model.UserLoginLog;
import com.example.platform.repository.UserLoginLogRepository;
import com.example.platform.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;

@Component
public class CustomAuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UserLoginLogRepository logRepository;
    private final UserService userService;

    public CustomAuthenticationSuccessHandler(UserLoginLogRepository logRepository, UserService userService) {
        this.logRepository = logRepository;
        this.userService = userService;
        setDefaultTargetUrl("/dashboard"); // Default landing page
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {
        String username = authentication.getName();
        userService.findByUsername(username).ifPresent(user -> {
            String ipAddress = request.getRemoteAddr();
            // Handle proxy headers if necessary (e.g. X-Forwarded-For), keeping it simple
            // for now as per local usage
            UserLoginLog log = new UserLoginLog(user, LocalDateTime.now(), ipAddress);
            logRepository.save(log);
        });

        super.onAuthenticationSuccess(request, response, authentication);
    }
}
