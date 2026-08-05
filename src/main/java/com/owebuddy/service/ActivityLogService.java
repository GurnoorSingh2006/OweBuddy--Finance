package com.owebuddy.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.owebuddy.model.ActivityLog;
import com.owebuddy.model.User;
import com.owebuddy.repository.ActivityLogRepository;

@Service
@Transactional
public class ActivityLogService {

    @Autowired
    private ActivityLogRepository activityLogRepository;

    @Async
    public void logActivity(String description, User user) {
        ActivityLog log = new ActivityLog(description, user);
        activityLogRepository.save(log);
        System.out.println("Audit Log saved: " + description + " for user " + user.getUsername());
    }
}
