package com.sara7a;

import model.Message;
import service.MessageService;
import service.MessageService.UserSummary;
import storage.DatabaseManager;

public class MessageServiceManualCheck {
    public static void main(String[] args) {
        MessageService messages = new MessageService(new DatabaseManager());

        UserSummary Test123 = messages.findUser("Test123")
                .orElseThrow(() -> new IllegalStateException("Register Test123 first"));
        UserSummary hello = messages.findUser("hello")
                .orElseThrow(() -> new IllegalStateException("Register hello first"));

        Message sent = messages.sendMessage(
                Test123.userId(),
                hello.userId(),
                "Manual test message"
        );
        System.out.println("Sent message ID: " + sent.getMessageId());

        System.out.println("Conversation:");
        for (Message message : messages.getConversation(Test123.userId(), hello.userId())) {
            System.out.printf("%d -> %d: %s (read=%s)%n",
                    message.getSenderId(),
                    message.getReceiverId(),
                    message.getContent(),
                    message.isRead());
        }

        int updated = messages.markAsRead(Test123.userId(), hello.userId());
        System.out.println("Messages marked read: " + updated);
    }
}