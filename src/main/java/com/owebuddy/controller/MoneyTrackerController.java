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
@RequestMapping("/api")
public class MoneyTrackerController {

    @Autowired
    private MoneyTrackerService moneyTrackerService;

    @Autowired
    private UserRepository userRepository;

    private User getCurrentUser() {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new RuntimeException("Logged in user not found in database"));
    }

    @GetMapping("/friends")
    public ResponseEntity<List<Friend>> getAllFriends() {
        User user = getCurrentUser();
        System.out.println("GET /api/friends called for user: " + user.getUsername());
        List<Friend> allFriends = moneyTrackerService.getAllFriends(user);
        return ResponseEntity.ok(allFriends);
    }

    @GetMapping("/friends/{id}")
    public ResponseEntity<Friend> getFriendById(@PathVariable Long id) {
        User user = getCurrentUser();
        System.out.println("GET /api/friends/" + id + " called for user: " + user.getUsername());
        Friend friend = moneyTrackerService.getFriendById(id, user);
        if (friend == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(friend);
    }

    @PostMapping("/friends")
    public ResponseEntity<?> addFriend(@RequestBody FriendDTO friendDTO) {
        User user = getCurrentUser();
        System.out.println("POST /api/friends called for user: " + user.getUsername() + ", name: " + friendDTO.getName());
        try {
            Friend friend = moneyTrackerService.addFriend(friendDTO, user);
            return ResponseEntity.status(HttpStatus.CREATED).body(friend);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/friends/{id}")
    public ResponseEntity<?> removeFriend(@PathVariable Long id) {
        User user = getCurrentUser();
        System.out.println("DELETE /api/friends/" + id + " called for user: " + user.getUsername());
        try {
            boolean removed = moneyTrackerService.removeFriend(id, user);
            if (!removed) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/expenses")
    public ResponseEntity<List<Expense>> getAllExpenses() {
        User user = getCurrentUser();
        System.out.println("GET /api/expenses called for user: " + user.getUsername());
        return ResponseEntity.ok(moneyTrackerService.getAllExpenses(user));
    }

    @PostMapping("/expenses")
    public ResponseEntity<?> addExpense(@RequestBody ExpenseDTO expenseDTO) {
        User user = getCurrentUser();
        System.out.println("POST /api/expenses called for user: " + user.getUsername() + ", description: " + expenseDTO.getDescription());
        try {
            Expense expense = moneyTrackerService.addExpense(expenseDTO, user);
            return ResponseEntity.status(HttpStatus.CREATED).body(expense);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/settlements")
    public ResponseEntity<List<Settlement>> getAllSettlements() {
        User user = getCurrentUser();
        System.out.println("GET /api/settlements called for user: " + user.getUsername());
        return ResponseEntity.ok(moneyTrackerService.getAllSettlements(user));
    }

    @PostMapping("/settlements")
    public ResponseEntity<?> addSettlement(@RequestBody SettlementDTO settlementDTO) {
        User user = getCurrentUser();
        System.out.println("POST /api/settlements called for user: " + user.getUsername() + ", amount: " + settlementDTO.getAmount());
        try {
            Settlement settlement = moneyTrackerService.addSettlement(settlementDTO, user);
            return ResponseEntity.status(HttpStatus.CREATED).body(settlement);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/debts")
    public ResponseEntity<List<Debt>> getDebts() {
        User user = getCurrentUser();
        System.out.println("GET /api/debts called for user: " + user.getUsername());
        return ResponseEntity.ok(moneyTrackerService.calculateDebts(user));
    }

    @GetMapping("/optimal-settlements")
    public ResponseEntity<List<Debt>> getOptimalSettlements() {
        User user = getCurrentUser();
        System.out.println("GET /api/optimal-settlements called for user: " + user.getUsername());
        return ResponseEntity.ok(moneyTrackerService.calculateOptimalSettlements(user));
    }

    @PostMapping("/send-reminder")
    public ResponseEntity<?> sendReminder(@RequestBody ReminderDTO reminderDTO) {
        User user = getCurrentUser();
        System.out.println("POST /api/send-reminder called for user: " + user.getUsername() + ", expense: " + reminderDTO.getDescription());
        try {
            moneyTrackerService.sendReminder(reminderDTO, user);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }
}
