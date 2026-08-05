package com.owebuddy.model;

import javax.persistence.*;
import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "settlements")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "user"})
public class Settlement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "from_friend_id", nullable = false)
    private Friend fromFriend;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "to_friend_id", nullable = false)
    private Friend toFriend;

    private double amount;
    private LocalDate timestamp;

    @Lob
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public Settlement() {
        this.timestamp = LocalDate.now();
    }

    public Settlement(Friend fromFriend, Friend toFriend, double amount, String notes, User user) {
        this.fromFriend = fromFriend;
        this.toFriend = toFriend;
        this.amount = amount;
        this.timestamp = LocalDate.now();
        this.notes = notes;
        this.user = user;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Friend getFromFriend() {
        return fromFriend;
    }

    public void setFromFriend(Friend fromFriend) {
        this.fromFriend = fromFriend;
    }

    public Friend getToFriend() {
        return toFriend;
    }

    public void setToFriend(Friend toFriend) {
        this.toFriend = toFriend;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public LocalDate getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDate timestamp) {
        this.timestamp = timestamp;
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

    public boolean involvesUser(Friend friend) {
        return fromFriend.equals(friend) || toFriend.equals(friend);
    }
}
