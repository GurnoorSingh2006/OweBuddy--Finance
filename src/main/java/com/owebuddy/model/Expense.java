package com.owebuddy.model;

import javax.persistence.*;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "expenses")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "user"})
public class Expense {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String description;

    private double amount;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "paid_by_id", nullable = false)
    private Friend paidBy;

    private LocalDate date;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "expense_split",
        joinColumns = @JoinColumn(name = "expense_id"),
        inverseJoinColumns = @JoinColumn(name = "friend_id")
    )
    private Set<Friend> splitBetween = new HashSet<>();

    private String category;
    
    @Lob
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public Expense() {
    }

    public Expense(String description, double amount, Friend paidBy, LocalDate date, Set<Friend> splitBetween, String category, String notes, User user) {
        this.description = description;
        this.amount = amount;
        this.paidBy = paidBy;
        this.date = date;
        this.splitBetween = new HashSet<>(splitBetween);
        this.category = category;
        this.notes = notes;
        this.user = user;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public Friend getPaidBy() {
        return paidBy;
    }

    public void setPaidBy(Friend paidBy) {
        this.paidBy = paidBy;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Set<Friend> getSplitBetween() {
        return splitBetween;
    }

    public void setSplitBetween(Set<Friend> splitBetween) {
        this.splitBetween = splitBetween;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public double getSplitAmount() {
        if (splitBetween == null || splitBetween.isEmpty()) {
            return 0.0;
        }
        return amount / splitBetween.size();
    }

    public boolean involvesUser(Friend friend) {
        return paidBy.equals(friend) || splitBetween.contains(friend);
    }
}
