package com.owebuddy.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.owebuddy.model.ActivityLog;
import com.owebuddy.model.User;
import com.owebuddy.repository.ActivityLogRepository;
import com.owebuddy.repository.UserRepository;
import com.owebuddy.security.UserDetailsImpl;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/activities")
public class ActivityLogController {

    @Autowired
    private ActivityLogRepository activityLogRepository;

    @Autowired
    private UserRepository userRepository;

    private User getCurrentUser() {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new RuntimeException("Logged in user not found in database"));
    }

    @GetMapping
    public ResponseEntity<List<ActivityLog>> getActivities() {
        User user = getCurrentUser();
        // Return recent 25 actions
        List<ActivityLog> logs = activityLogRepository.findByUserOrderByTimestampDesc(user).stream()
                .limit(25)
                .collect(Collectors.toList());
        return ResponseEntity.ok(logs);
    }
}
