package com.banking_system.bank.notification;

public interface NotificationSender {

    void send(
            String recipient,
            String message
    );
}