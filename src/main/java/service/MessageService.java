package service;

import model.Message;
import model.User;
import storage.DatabaseManager;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;

public final class MessageService {
    private static final Comparator<Message> OLDEST_FIRST = Comparator
            .comparing(Message::getSentAt)
            .thenComparingInt(Message::getMessageId);
    private static final Comparator<Message> NEWEST_FIRST = OLDEST_FIRST.reversed();

    private final DatabaseManager databaseManager;

    public MessageService(DatabaseManager databaseManager) {
        if (databaseManager == null) {
            throw new IllegalArgumentException("Database manager must not be null");
        }
        this.databaseManager = databaseManager;
    }

    public Optional<UserSummary> findUser(String username) {
        if (username == null || username.isBlank()) return Optional.empty();
        String query = username.trim();
        return databaseManager.getUsers().values().stream()
                .filter(user -> user.getUsername().equalsIgnoreCase(query))
                .map(user -> new UserSummary(user.getUserId(), user.getUsername()))
                .findFirst();
    }

    public Message sendMessage(int senderId, int receiverId, String content) {
        validateUsers(senderId, receiverId);
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Message content must not be empty");
        }

        int messageId = nextMessageId();
        Message message = new Message(messageId, senderId, receiverId,
                content.trim(), false, LocalDateTime.now());
        databaseManager.getUsers().get(senderId).getSentMessages().addLast(message);
        databaseManager.getUsers().get(receiverId).getReceivedMessages().add(message);
        return message;
    }

    public List<Message> getConversation(int firstUserId, int secondUserId) {
        validateUsers(firstUserId, secondUserId);
        List<Message> conversation = new ArrayList<>();
        for (User user : databaseManager.getUsers().values()) {
            for (Message message : user.getSentMessages()) {
                if ((message.getSenderId() == firstUserId && message.getReceiverId() == secondUserId)
                        || (message.getSenderId() == secondUserId && message.getReceiverId() == firstUserId)) {
                    conversation.add(message);
                }
            }
        }
        conversation.sort(OLDEST_FIRST);
        return List.copyOf(conversation);
    }

    public List<Message> getInbox(int receiverId) {
        User receiver = requireUser(receiverId);
        return receiver.getReceivedMessages().stream()
                .sorted(NEWEST_FIRST)
                .toList();
    }

    public List<Message> getSentMessages(int senderId) {
        User sender = requireUser(senderId);
        return sender.getSentMessages().stream()
                .sorted(NEWEST_FIRST)
                .toList();
    }

    public List<Message> getReceivedMessages(int receiverId, int senderId) {
        validateUsers(receiverId, senderId);
        return databaseManager.getUsers().get(receiverId).getReceivedMessages().stream()
                .filter(message -> message.getSenderId() == senderId)
                .sorted(NEWEST_FIRST)
                .toList();
    }

    public int markAsRead(int senderId, int receiverId) {
        validateUsers(senderId, receiverId);
        int updated = 0;
        for (Message message : databaseManager.getUsers().get(receiverId).getReceivedMessages()) {
            if (message.getSenderId() == senderId && !message.isRead()) {
                message.setRead(true);
                updated++;
            }
        }
        return updated;
    }

    public Optional<Message> undoLastSentMessage(int senderId) {
        User sender = requireUser(senderId);
        Optional<Message> latest = sender.getSentMessages().stream().max(OLDEST_FIRST);
        if (latest.isEmpty()) return Optional.empty();

        Message message = latest.get();
        sender.getSentMessages().remove(message);
        User receiver = databaseManager.getUsers().get(message.getReceiverId());
        if (receiver != null) {
            receiver.getReceivedMessages().remove(message);
        }
        for (User user : databaseManager.getUsers().values()) {
            user.getFavoriteMessageIds().remove(message.getMessageId());
        }
        return Optional.of(message);
    }

    public void validateUsers(int firstId, int secondId) {
        if (firstId <= 0 || secondId <= 0) {
            throw new IllegalArgumentException("User IDs must be positive");
        }
        if (firstId == secondId) {
            throw new IllegalArgumentException("Users must be different");
        }
        requireUser(firstId);
        requireUser(secondId);
    }

    private User requireUser(int userId) {
        if (userId <= 0) throw new IllegalArgumentException("User ID must be positive");
        User user = databaseManager.getUsers().get(userId);
        if (user == null) throw new IllegalArgumentException("User does not exist: " + userId);
        return user;
    }

    private int nextMessageId() {
        return databaseManager.getUsers().values().stream()
                .flatMap(user -> user.getSentMessages().stream())
                .mapToInt(Message::getMessageId)
                .max().orElse(0) + 1;
    }

    public record UserSummary(int userId, String username) {}
}
