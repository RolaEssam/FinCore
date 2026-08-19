package com.banking_system.bank.notification;

public class EmailNotificationSender
        implements NotificationSender {

    @Override
    public void send(
            String recipient,
            String message
    ) {

        System.out.println(
                "Sending EMAIL to: " + recipient
        );

        System.out.println(
                "Message: " + message
        );
    }
}