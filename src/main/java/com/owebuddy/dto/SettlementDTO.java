package com.owebuddy.dto;

public class SettlementDTO {
    private Long fromFriendId;
    private Long toFriendId;
    private double amount;
    private String notes;
    private boolean sendNotifications;

    public SettlementDTO() {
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

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public boolean isSendNotifications() {
        return sendNotifications;
    }

    public void setSendNotifications(boolean sendNotifications) {
        this.sendNotifications = sendNotifications;
    }
}
