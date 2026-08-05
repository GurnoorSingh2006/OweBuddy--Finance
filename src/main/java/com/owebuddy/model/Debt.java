package com.owebuddy.model;

public class Debt {
    private Friend fromFriend;
    private Friend toFriend;
    private double amount;
    private String fromFriendName;
    private String toFriendName;
    private Long fromFriendId;
    private Long toFriendId;

    public Debt() {
    }

    public Debt(Friend fromFriend, Friend toFriend, double amount) {
        this.fromFriend = fromFriend;
        this.toFriend = toFriend;
        this.amount = amount;
        this.fromFriendName = fromFriend.getName();
        this.toFriendName = toFriend.getName();
        this.fromFriendId = fromFriend.getId();
        this.toFriendId = toFriend.getId();
    }

    public Friend getFromFriend() {
        return fromFriend;
    }

    public void setFromFriend(Friend fromFriend) {
        this.fromFriend = fromFriend;
        this.fromFriendName = fromFriend.getName();
        this.fromFriendId = fromFriend.getId();
    }

    public Friend getToFriend() {
        return toFriend;
    }

    public void setToFriend(Friend toFriend) {
        this.toFriend = toFriend;
        this.toFriendName = toFriend.getName();
        this.toFriendId = toFriend.getId();
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getFromFriendName() {
        return fromFriendName;
    }

    public void setFromFriendName(String fromFriendName) {
        this.fromFriendName = fromFriendName;
    }

    public String getToFriendName() {
        return toFriendName;
    }

    public void setToFriendName(String toFriendName) {
        this.toFriendName = toFriendName;
    }

    public Long getFromFriendId() {
        return fromFriendId;
    }

    public void setFromFriendId(Long fromFriendId) {
        this.fromFriendId = fromFriendId;
    }

    public Long getToFriendId() {
        return toFriendId;
    }

    public void setToFriendId(Long toFriendId) {
        this.toFriendId = toFriendId;
    }
}
