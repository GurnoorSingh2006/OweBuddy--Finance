package com.owebuddy.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.owebuddy.model.Expense;
import com.owebuddy.model.Friend;
import com.owebuddy.model.User;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByUser(User user);
    Optional<Expense> findByIdAndUser(Long id, User user);
    List<Expense> findByPaidByAndUser(Friend friend, User user);
    List<Expense> findBySplitBetweenContainingAndUser(Friend friend, User user);
}
