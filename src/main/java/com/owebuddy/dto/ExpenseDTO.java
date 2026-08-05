package com.owebuddy.dto;

import java.time.LocalDate;
import java.util.List;

public class ExpenseDTO {
    private String description;
    private double amount;
    private Long paidById;
    private LocalDate date;
    private List<Long> splitBetweenIds;
    private String category;
    private String notes;
    private boolean sendNotifications;
    private Long groupId;
    private String currency;

    public ExpenseDTO() {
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

    public Long getPaidById() {
        return paidById;
    }

    public void setPaidById(Long paidById) {
        this.paidById = paidById;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public List<Long> getSplitBetweenIds() {
        return splitBetweenIds;
    }

    public void setSplitBetweenIds(List<Long> splitBetweenIds) {
        this.splitBetweenIds = splitBetweenIds;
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

    public boolean isSendNotifications() {
        return sendNotifications;
    }

    public void setSendNotifications(boolean sendNotifications) {
        this.sendNotifications = sendNotifications;
    }

    public Long getGroupId() {
        return groupId;
    }

    public void setGroupId(Long groupId) {
        this.groupId = groupId;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
}
