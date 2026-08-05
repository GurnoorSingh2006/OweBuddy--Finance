package com.owebuddy.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import com.owebuddy.model.*;
import com.owebuddy.dto.*;
import com.owebuddy.service.MoneyTrackerService;
import com.owebuddy.repository.UserRepository;
import com.owebuddy.security.UserDetailsImpl;
import java.util.List;

@RestController
@RequestMapping("/api/groups")
public class GroupController {

    @Autowired
    private MoneyTrackerService moneyTrackerService;

    @Autowired
    private UserRepository userRepository;

    private User getCurrentUser() {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new RuntimeException("Logged in user not found in database"));
    }

    @GetMapping
    public ResponseEntity<List<Group>> getAllGroups() {
        User user = getCurrentUser();
        return ResponseEntity.ok(moneyTrackerService.getAllGroups(user));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Group> getGroupById(@PathVariable Long id) {
        User user = getCurrentUser();
        Group group = moneyTrackerService.getGroupById(id, user);
        if (group == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(group);
    }

    @PostMapping
    public ResponseEntity<?> addGroup(@RequestBody GroupDTO groupDTO) {
        User user = getCurrentUser();
        try {
            Group group = moneyTrackerService.addGroup(groupDTO, user);
            return ResponseEntity.status(HttpStatus.CREATED).body(group);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteGroup(@PathVariable Long id) {
        User user = getCurrentUser();
        boolean deleted = moneyTrackerService.deleteGroup(id, user);
        if (!deleted) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok().build();
    }
}
