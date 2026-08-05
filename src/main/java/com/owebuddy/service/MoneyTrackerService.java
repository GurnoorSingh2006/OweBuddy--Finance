package com.owebuddy.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.owebuddy.model.*;
import com.owebuddy.dto.*;
import com.owebuddy.repository.*;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class MoneyTrackerService {

    @Autowired
    private FriendRepository friendRepository;

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private SettlementRepository settlementRepository;

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private ActivityLogService activityLogService;

    @Autowired
    private CurrencyService currencyService;

    public List<Friend> getAllFriends(User user) {
        return friendRepository.findByUser(user);
    }

    public Friend getFriendById(Long id, User user) {
        return friendRepository.findByIdAndUser(id, user).orElse(null);
    }

    public Friend addFriend(FriendDTO friendDTO, User user) {
        if (friendRepository.existsByNameIgnoreCaseAndUser(friendDTO.getName(), user)) {
            throw new IllegalArgumentException("A friend with this name already exists");
        }

        Friend friend = new Friend(friendDTO.getName(), user);
        friend.setEmail(friendDTO.getEmail());
        Friend savedFriend = friendRepository.save(friend);
        activityLogService.logActivity("Friend added: " + savedFriend.getName(), user);
        return savedFriend;
    }

    public boolean removeFriend(Long id, User user) {
        Friend friend = getFriendById(id, user);
        if (friend == null) {
            return false;
        }

        if (Math.abs(friend.getBalance()) > 0.01) {
            throw new IllegalStateException(
                    "Cannot remove friend '" + friend.getName() + "' with balance: " + friend.getBalance()
            );
        }

        List<Expense> paidExpenses = expenseRepository.findByPaidByAndUser(friend, user);
        List<Expense> participatedExpenses = expenseRepository.findBySplitBetweenContainingAndUser(friend, user);

        for (Expense expense : paidExpenses) {
            if (expense.getSplitBetween().size() == 1 && expense.getSplitBetween().contains(friend)) {
                expenseRepository.delete(expense);
            }
        }

        for (Expense expense : participatedExpenses) {
            if (!expense.getPaidBy().equals(friend)) {
                expense.getSplitBetween().remove(friend);
                if (expense.getSplitBetween().isEmpty()) {
                    expenseRepository.delete(expense);
                } else {
                    expenseRepository.save(expense);
                }
            }
        }

        List<Settlement> settlements = settlementRepository.findByFromFriendOrToFriendAndUser(friend, friend, user);
        for (Settlement settlement : settlements) {
            settlementRepository.delete(settlement);
        }

        String friendName = friend.getName();
        friendRepository.delete(friend);
        
        // Flush changes before recalculating
        friendRepository.flush();
        expenseRepository.flush();
        settlementRepository.flush();

        recalculateAllBalances(user);
        
        activityLogService.logActivity("Friend deleted: " + friendName, user);

        return true;
    }

    public List<Expense> getAllExpenses(User user) {
        return expenseRepository.findByUser(user);
    }

    public Expense getExpenseById(Long id, User user) {
        return expenseRepository.findByIdAndUser(id, user).orElse(null);
    }

    public Expense addExpense(ExpenseDTO expenseDTO, User user) {
        Friend paidBy = getFriendById(expenseDTO.getPaidById(), user);
        if (paidBy == null) {
            throw new IllegalArgumentException("Payer not found");
        }

        Set<Friend> splitBetween = new HashSet<>();
        for (Long friendId : expenseDTO.getSplitBetweenIds()) {
            Friend friend = getFriendById(friendId, user);
            if (friend != null) {
                splitBetween.add(friend);
            }
        }

        if (splitBetween.isEmpty()) {
            throw new IllegalArgumentException("No valid friends to split with");
        }

        Group group = expenseDTO.getGroupId() != null ? groupRepository.findByIdAndUser(expenseDTO.getGroupId(), user).orElse(null) : null;
        double rate = currencyService.getRate(expenseDTO.getCurrency());

        Expense expense = new Expense(
                expenseDTO.getDescription(),
                expenseDTO.getAmount(),
                paidBy,
                expenseDTO.getDate(),
                splitBetween,
                expenseDTO.getCategory(),
                expenseDTO.getNotes(),
                user,
                group,
                expenseDTO.getCurrency(),
                rate
        );

        expense = expenseRepository.save(expense);
        
        // Save dependency states before recalculating
        expenseRepository.flush();
        
        recalculateAllBalances(user);

        String currencyCode = expense.getCurrency();
        String groupMsg = group != null ? " in group '" + group.getName() + "'" : "";
        activityLogService.logActivity("Expense added: " + expense.getDescription() + groupMsg + " (" + currencyCode + " " + expense.getAmount() + ")", user);

        if (expenseDTO.isSendNotifications()) {
            sendDebtNotifications(expense);
        }

        return expense;
    }

    private void sendDebtNotifications(Expense expense) {
        double splitAmount = expense.getSplitAmount();
        Friend payer = expense.getPaidBy();

        for (Friend friend : expense.getSplitBetween()) {
            if (!friend.equals(payer)) {
                emailService.sendDebtNotification(friend, payer, splitAmount, expense.getDescription());
            }
        }
    }

    public void sendReminder(ReminderDTO reminderDTO, User user) {
        Friend debtor = getFriendById(reminderDTO.getDebtorId(), user);
        Friend creditor = getFriendById(reminderDTO.getCreditorId(), user);
        
        if (debtor == null || creditor == null) {
            throw new IllegalArgumentException("Debtor or creditor not found");
        }

        emailService.sendReminderEmail(
            debtor, 
            creditor, 
            reminderDTO.getAmount(), 
            reminderDTO.getDescription(), 
            reminderDTO.getNotes()
        );
    }

    public void recalculateAllBalances(User user) {
        List<Friend> allFriends = friendRepository.findByUser(user);
        for (Friend friend : allFriends) {
            friend.setBalance(0);
        }
        friendRepository.saveAll(allFriends);
        friendRepository.flush();

        List<Expense> allExpenses = expenseRepository.findByUser(user);
        for (Expense expense : allExpenses) {
            double splitAmount = expense.getSplitAmount();
            Friend payer = expense.getPaidBy();
            
            if (expense.getSplitBetween().contains(payer)) {
                payer.setBalance(payer.getBalance() + expense.getAmount() - splitAmount);
            } else {
                payer.setBalance(payer.getBalance() + expense.getAmount());
            }

            for (Friend friend : expense.getSplitBetween()) {
                if (!friend.equals(payer)) {
                    friend.setBalance(friend.getBalance() - splitAmount);
                }
            }
        }
        
        friendRepository.saveAll(allFriends);
        friendRepository.flush();

        List<Settlement> allSettlements = settlementRepository.findByUser(user);
        for (Settlement settlement : allSettlements) {
            Friend fromFriend = settlement.getFromFriend();
            Friend toFriend = settlement.getToFriend();

            fromFriend.setBalance(fromFriend.getBalance() + settlement.getAmount());
            toFriend.setBalance(toFriend.getBalance() - settlement.getAmount());
        }

        friendRepository.saveAll(allFriends);
        friendRepository.flush();
    }

    public List<Settlement> getAllSettlements(User user) {
        return settlementRepository.findByUser(user);
    }

    public Settlement addSettlement(SettlementDTO settlementDTO, User user) {
        Friend fromFriend = getFriendById(settlementDTO.getFromFriendId(), user);
        Friend toFriend = getFriendById(settlementDTO.getToFriendId(), user);

        if (fromFriend == null || toFriend == null) {
            throw new IllegalArgumentException("One or both friends not found");
        }

        if (fromFriend.equals(toFriend)) {
            throw new IllegalArgumentException("Cannot settle with yourself");
        }

        Settlement settlement = new Settlement(
                fromFriend,
                toFriend,
                settlementDTO.getAmount(),
                settlementDTO.getNotes(),
                user
        );

        settlement = settlementRepository.save(settlement);
        settlementRepository.flush();

        fromFriend.setBalance(fromFriend.getBalance() + settlementDTO.getAmount());
        toFriend.setBalance(toFriend.getBalance() - settlementDTO.getAmount());

        friendRepository.save(fromFriend);
        friendRepository.save(toFriend);
        friendRepository.flush();

        activityLogService.logActivity("Settlement logged: " + fromFriend.getName() + " reimbursed " + toFriend.getName() + " $" + settlement.getAmount(), user);

        if (settlementDTO.isSendNotifications()) {
            emailService.sendSettlementNotification(fromFriend, toFriend, settlementDTO.getAmount());
        }

        return settlement;
    }

    // ================= GROUP MANAGEMENT =================

    public List<Group> getAllGroups(User user) {
        return groupRepository.findByUser(user);
    }

    public Group getGroupById(Long id, User user) {
        return groupRepository.findByIdAndUser(id, user).orElse(null);
    }

    public Group addGroup(GroupDTO groupDTO, User user) {
        Set<Friend> members = new HashSet<>();
        for (Long friendId : groupDTO.getMemberIds()) {
            Friend friend = getFriendById(friendId, user);
            if (friend != null) {
                members.add(friend);
            }
        }

        Group group = new Group(
                groupDTO.getName(),
                groupDTO.getDescription(),
                groupDTO.getType(),
                user,
                members
        );

        Group savedGroup = groupRepository.save(group);
        activityLogService.logActivity("Group created: " + savedGroup.getName(), user);
        return savedGroup;
    }

    public boolean deleteGroup(Long id, User user) {
        Group group = getGroupById(id, user);
        if (group == null) {
            return false;
        }

        // Dissociate group from expenses
        List<Expense> expenses = expenseRepository.findByUser(user);
        for (Expense expense : expenses) {
            if (group.equals(expense.getGroup())) {
                expense.setGroup(null);
                expenseRepository.save(expense);
            }
        }
        expenseRepository.flush();

        String name = group.getName();
        groupRepository.delete(group);
        activityLogService.logActivity("Group deleted: " + name, user);
        return true;
    }

    public List<Debt> calculateDebts(User user) {
        List<Debt> debts = new ArrayList<>();
        List<Friend> allFriends = friendRepository.findByUser(user);

        List<Friend> debtors = allFriends.stream()
                .filter(f -> f.getBalance() < -0.01)
                .collect(Collectors.toList());

        List<Friend> creditors = allFriends.stream()
                .filter(f -> f.getBalance() > 0.01)
                .collect(Collectors.toList());

        for (Friend debtor : debtors) {
            double remainingDebt = Math.abs(debtor.getBalance());

            for (Friend creditor : creditors) {
                if (remainingDebt <= 0.01 || creditor.getBalance() <= 0.01) continue;

                double paymentAmount = Math.min(remainingDebt, creditor.getBalance());

                if (paymentAmount > 0.01) {
                    debts.add(new Debt(debtor, creditor, paymentAmount));
                    remainingDebt -= paymentAmount;
                }

                if (remainingDebt <= 0.01) break;
            }
        }

        return debts;
    }

    public List<Debt> calculateOptimalSettlements(User user) {
        List<Debt> settlements = new ArrayList<>();
        List<Friend> allFriends = friendRepository.findByUser(user);

        // Make transient copies of the friends to simulate settlement matching without affecting database state
        List<Friend> workingFriends = allFriends.stream()
                .map(Friend::copy)
                .collect(Collectors.toList());

        List<Friend> debtors = workingFriends.stream()
                .filter(f -> f.getBalance() < -0.01)
                .sorted(Comparator.comparing(Friend::getBalance))
                .collect(Collectors.toList());

        List<Friend> creditors = workingFriends.stream()
                .filter(f -> f.getBalance() > 0.01)
                .sorted(Comparator.comparing(Friend::getBalance).reversed())
                .collect(Collectors.toList());

        for (Friend debtor : debtors) {
            double remainingDebt = Math.abs(debtor.getBalance());

            for (Friend creditor : creditors) {
                if (remainingDebt <= 0.01 || creditor.getBalance() <= 0.01) continue;

                double paymentAmount = Math.min(remainingDebt, creditor.getBalance());

                if (paymentAmount > 0.01) {
                    Friend originalDebtor = findFriendByName(debtor.getName(), allFriends);
                    Friend originalCreditor = findFriendByName(creditor.getName(), allFriends);

                    if (originalDebtor != null && originalCreditor != null) {
                        settlements.add(new Debt(originalDebtor, originalCreditor, paymentAmount));
                    }

                    remainingDebt -= paymentAmount;
                    creditor.setBalance(creditor.getBalance() - paymentAmount);
                }

                if (remainingDebt <= 0.01) break;
            }
        }

        return settlements;
    }

    private Friend findFriendByName(String name, List<Friend> friendsList) {
        return friendsList.stream()
                .filter(f -> f.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }
}
