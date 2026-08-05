package com.owebuddy.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import com.owebuddy.model.Friend;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Async
    public void sendDebtNotification(Friend debtor, Friend creditor, double amount, String expenseDescription) {
        if (debtor.getEmail() == null || debtor.getEmail().isEmpty()) {
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(debtor.getEmail());
        message.setSubject("You owe money to " + creditor.getName());
        message.setText(
                "Hello " + debtor.getName() + ",\n\n" +
                        "This is a reminder that you owe $" + String.format("%.2f", amount) + " to " + creditor.getName() +
                        " for the expense: " + expenseDescription + ".\n\n" +
                        "Please settle this debt at your earliest convenience.\n\n" +
                        "Thank you,\n" +
                        "OweBuddy App"
        );

        try {
            mailSender.send(message);
            System.out.println("Debt notification email sent to " + debtor.getEmail());
        } catch (Exception e) {
            System.err.println("Failed to send email to " + debtor.getEmail() + ": " + e.getMessage());
        }
    }

    @Async
    public void sendReminderEmail(Friend debtor, Friend creditor, double amount, String expenseDescription, String notes) {
        if (debtor.getEmail() == null || debtor.getEmail().isEmpty()) {
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(debtor.getEmail());
        message.setSubject("Reminder: You owe money to " + creditor.getName());
        
        StringBuilder emailBody = new StringBuilder();
        emailBody.append("Hello ").append(debtor.getName()).append(",\n\n");
        emailBody.append("This is a friendly reminder that you owe $").append(String.format("%.2f", amount));
        emailBody.append(" to ").append(creditor.getName());
        emailBody.append(" for the expense: ").append(expenseDescription).append(".\n\n");
        
        if (notes != null && !notes.trim().isEmpty()) {
            emailBody.append("Additional note: ").append(notes.trim()).append("\n\n");
        }
        
        emailBody.append("Please settle this debt when convenient.\n\n");
        emailBody.append("Thank you,\n");
        emailBody.append("OweBuddy App");
        
        message.setText(emailBody.toString());

        try {
            mailSender.send(message);
            System.out.println("Reminder email sent to " + debtor.getEmail());
        } catch (Exception e) {
            System.err.println("Failed to send reminder email to " + debtor.getEmail() + ": " + e.getMessage());
        }
    }

    @Async
    public void sendSettlementNotification(Friend payer, Friend receiver, double amount) {
        if (payer.getEmail() != null && !payer.getEmail().isEmpty()) {
            SimpleMailMessage payerMessage = new SimpleMailMessage();
            payerMessage.setTo(payer.getEmail());
            payerMessage.setSubject("Payment Recorded");
            payerMessage.setText(
                    "Hello " + payer.getName() + ",\n\n" +
                            "Your payment of $" + String.format("%.2f", amount) + " to " + receiver.getName() +
                            " has been recorded in the OweBuddy app.\n\n" +
                            "Thank you,\n" +
                            "OweBuddy App"
            );

            try {
                mailSender.send(payerMessage);
                System.out.println("Settlement notification email sent to payer: " + payer.getEmail());
            } catch (Exception e) {
                System.err.println("Failed to send email to " + payer.getEmail() + ": " + e.getMessage());
            }
        }

        if (receiver.getEmail() != null && !receiver.getEmail().isEmpty()) {
            SimpleMailMessage receiverMessage = new SimpleMailMessage();
            receiverMessage.setTo(receiver.getEmail());
            receiverMessage.setSubject("Payment Received");
            receiverMessage.setText(
                    "Hello " + receiver.getName() + ",\n\n" +
                            "A payment of $" + String.format("%.2f", amount) + " from " + payer.getName() +
                            " has been recorded in the OweBuddy app.\n\n" +
                            "Thank you,\n" +
                            "OweBuddy App"
            );

            try {
                mailSender.send(receiverMessage);
                System.out.println("Settlement notification email sent to receiver: " + receiver.getEmail());
            } catch (Exception e) {
                System.err.println("Failed to send email to " + receiver.getEmail() + ": " + e.getMessage());
            }
        }
    }
}
