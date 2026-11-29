package service;

import model.Message;
import model.User;
import storage.DatabaseManager;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public final class FavoriteService {
    private final DatabaseManager databaseManager;

    public FavoriteService(DatabaseManager databaseManager) {
        if (databaseManager == null) {
            throw new IllegalArgumentException("Database manager must not be null");
        }
        this.databaseManager = databaseManager;
    }

    public void addFavorite(int userId, int messageId) {
        Message message = requireMessageForUser(userId, messageId);
        User user = databaseManager.getUsers().get(userId);
        if (!user.getFavoriteMessageIds().add(message.getMessageId())) {
            throw new IllegalArgumentException("Message is already in favorites");
        }
    }

    public void removeFavorite(int userId, int messageId) {
        requireMessageForUser(userId, messageId);
        databaseManager.getUsers().get(userId).getFavoriteMessageIds().remove(messageId);
    }

    public List<Message> getFavoriteMessages(int userId) {
        User user = requireUser(userId);
        return user.getFavoriteMessageIds().stream()
                .map(this::findMessage)
                .filter(message -> message != null)
                .sorted(Comparator.comparing(Message::getSentAt)
                        .thenComparingInt(Message::getMessageId))
                .toList();
    }

    public Optional<Message> removeOldestFavorite(int userId) {
        List<Message> favorites = getFavoriteMessages(userId);
        if (favorites.isEmpty()) return Optional.empty();
        Message oldest = favorites.getFirst();
        databaseManager.getUsers().get(userId).getFavoriteMessageIds().remove(oldest.getMessageId());
        return Optional.of(oldest);
    }

    public boolean isFavorite(int userId, int messageId) {
        requireMessageForUser(userId, messageId);
        return databaseManager.getUsers().get(userId).getFavoriteMessageIds().contains(messageId);
    }

    private Message requireMessageForUser(int userId, int messageId) {
        User user = requireUser(userId);
        if (messageId <= 0) throw new IllegalArgumentException("Message ID must be positive");
        Message message = findMessage(messageId);
        if (message == null || (message.getSenderId() != userId && message.getReceiverId() != userId)) {
            throw new IllegalArgumentException("Message does not belong to a conversation with this user");
        }
        return message;
    }

    private User requireUser(int userId) {
        if (userId <= 0) throw new IllegalArgumentException("User ID must be positive");
        User user = databaseManager.getUsers().get(userId);
        if (user == null) throw new IllegalArgumentException("User does not exist: " + userId);
        return user;
    }

    private Message findMessage(int messageId) {
        return databaseManager.getUsers().values().stream()
                .flatMap(user -> user.getSentMessages().stream())
                .filter(message -> message.getMessageId() == messageId)
                .findFirst().orElse(null);
    }
}
