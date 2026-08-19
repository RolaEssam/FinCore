package com.banking_system.bank.notification;

public class SmsNotificationSender
        implements NotificationSender {

    @Override
    public void send(
            String recipient,
            String message
    ) {

        System.out.println(
                "Sending SMS to: " + recipient
        );

        System.out.println(
                "Message: " + message
        );
    }
}